package com.simha.app.care

import android.content.Context
import com.simha.app.R
import com.simha.app.SimhaApp
import com.simha.app.ServiceLocator
import com.simha.app.data.Medicine
import com.simha.app.data.jo
import com.simha.app.forLang
import com.simha.app.logic.parseTime
import com.simha.app.wake.Wake
import kotlinx.coroutines.flow.first
import java.time.ZoneId

object RefillStore {
    data class Offer(val kind: String, val ids: List<String>, val from: Long, val until: Long)

    private fun p(c: Context) = c.applicationContext.getSharedPreferences("refill", Context.MODE_PRIVATE)

    fun long(c: Context, k: String): Long = p(c).getLong(k, 0L)

    fun str(c: Context, k: String): String = p(c).getString(k, "").orEmpty()

    fun put(c: Context, k: String, v: Long) = p(c).edit().putLong(k, v).apply()

    fun put(c: Context, k: String, v: String) = p(c).edit().putString(k, v).apply()

    fun offer(c: Context, now: Long): Offer? {
        val sp = p(c)
        val kind = sp.getString("offer_kind", null) ?: return null
        val from = sp.getLong("offer_from", 0L)
        val until = sp.getLong("offer_until", 0L)
        if (now > until) {
            clearOffer(c)
            return null
        }
        if (now < from) return null
        return Offer(kind, sp.getString("offer_ids", "").orEmpty().split(",").filter { it.isNotBlank() }, from, until)
    }

    fun setOffer(c: Context, kind: String, ids: List<String>, from: Long, until: Long) {
        p(c).edit().putString("offer_kind", kind).putString("offer_ids", ids.joinToString(",")).putLong("offer_from", from).putLong("offer_until", until).apply()
    }

    fun clearOffer(c: Context) {
        p(c).edit().remove("offer_kind").remove("offer_ids").remove("offer_from").remove("offer_until").apply()
    }
}

object RefillWatch {
    private const val OFFER_WINDOW_MS = 30 * 60_000L
    private const val FAMILY_RETRY_MS = 60 * 60_000L
    private val chemistWords = Regex("chemist|pharmac|medical store|medicals|दवा|केमिस्ट|ఫార్మ|ಫಾರ್ಮ|பார்மசி")

    suspend fun chemist(sl: ServiceLocator): Pair<String, String>? =
        sl.repo.contactsNow().firstOrNull { c ->
            c.phone.isNotBlank() && (c.role.equals("chemist", true) || c.role.equals("pharmacy", true) || chemistWords.containsMatchIn(c.name.lowercase()))
        }?.let { it.name to it.phone }

    suspend fun states(sl: ServiceLocator): List<Pair<Medicine, RefillState>> =
        sl.guardian.medicines().first().filter { it.active }.map { it to Refill.stateOf(it) }

    suspend fun run(ctx: Context, now: Long = System.currentTimeMillis()) {
        val app = ctx.applicationContext
        val sl = (app as SimhaApp).sl
        val p = sl.prefs.snap()
        if (p.role != "self" || !p.setup || !p.running) return
        val zone = ZoneId.systemDefault()
        val meds = sl.guardian.medicines().first().filter { it.active }
        val items = meds.map { Refill.itemOf(it) }
        items.filter { Refill.staleStage(it) }.forEach { sl.guardian.setRefillNotice(it.id, Refill.STAGE_NONE, 0L) }
        syncFamily(app, sl, items, now)
        if (RefillStore.long(app, "fire_at") > now) return
        val soon = Refill.soon(items)
        val done = Refill.finished(items)
        val drift = if (soon.isEmpty() && done.isEmpty()) driftPick(app, sl, meds, now) else null
        if (soon.isEmpty() && done.isEmpty() && drift == null) return
        val lc = app.forLang(p.lang)
        val ui = Wake.ui(app)
        val (ws, we) = Refill.window(parseTime(ui.morning), parseTime(ui.evening))
        val at = Refill.reminderAt(now, zone, meds.flatMap { it.times }, ws, we)
        val hasChemist = chemist(sl) != null
        val text = compose(lc, soon, done, drift, hasChemist)
        Wake.scheduleFollowUp(app, at, text)
        soon.forEach { sl.guardian.setRefillNotice(it.id, Refill.STAGE_SOON, now) }
        done.forEach { sl.guardian.setRefillNotice(it.id, Refill.STAGE_DONE, now) }
        RefillStore.put(app, "fire_at", at)
        when {
            soon.isNotEmpty() -> RefillStore.setOffer(app, "remind", soon.map { it.id }, at - 60_000L, at + OFFER_WINDOW_MS)
            done.isNotEmpty() && hasChemist -> RefillStore.setOffer(app, "chemist", done.map { it.id }, at - 60_000L, at + OFFER_WINDOW_MS)
            drift != null -> {
                RefillStore.setOffer(app, "drift", listOf(drift.id), at - 60_000L, at + OFFER_WINDOW_MS)
                RefillStore.put(app, "last_drift", now)
            }
            else -> RefillStore.clearOffer(app)
        }
        sl.repo.audit("refill_notice", jo("soon" to soon.size, "done" to done.size, "drift" to (drift != null)))
    }

    private suspend fun syncFamily(app: Context, sl: ServiceLocator, items: List<RefillItem>, now: Long) {
        val sig = Refill.signature(items)
        if (sig == RefillStore.str(app, "fam_sig")) return
        if (now - RefillStore.long(app, "fam_try") < FAMILY_RETRY_MS) return
        RefillStore.put(app, "fam_try", now)
        val ok = sl.family.pushRefill(
            items.filter { it.state.low && !it.state.finished }.map { it.name },
            items.filter { it.state.finished }.map { it.name },
        )
        if (ok) RefillStore.put(app, "fam_sig", sig)
    }

    private suspend fun driftPick(app: Context, sl: ServiceLocator, meds: List<Medicine>, now: Long): Medicine? {
        val last = RefillStore.long(app, "last_drift")
        if (now - last < Refill.DRIFT_EVERY_DAYS * 86_400_000L) return null
        val logs = sl.guardian.doses(now - 7 * 86_400_000L).first()
        return meds.firstOrNull { m ->
            val st = Refill.stateOf(m)
            val missed = logs.any { it.medicineId == m.id && it.status != "taken" }
            Refill.driftDue(m.stock, m.stockAt, last, now, missed, st.asNeeded)
        }
    }

    private fun compose(lc: Context, soon: List<RefillItem>, done: List<RefillItem>, drift: Medicine?, chemist: Boolean): String {
        val parts = ArrayList<String>()
        if (done.size == 1) parts += lc.getString(R.string.rf_done_one, done[0].name)
        else if (done.size > 1) parts += lc.getString(R.string.rf_done_many, done.joinToString(", ") { it.name })
        if (soon.size == 1) {
            val s = soon[0]
            parts += when {
                s.state.asNeeded -> lc.getString(R.string.rf_low_asneeded, s.name, s.state.stock ?: 0)
                (s.state.daysLeft ?: 0) <= 0 -> lc.getString(R.string.rf_soon_today, s.name)
                s.state.daysLeft == 1 -> lc.getString(R.string.rf_soon_1, s.name)
                else -> lc.getString(R.string.rf_soon_n, s.name, s.state.daysLeft ?: 0)
            }
        } else if (soon.size > 1) parts += lc.getString(R.string.rf_soon_many, soon.joinToString(", ") { it.name })
        if (soon.isEmpty() && done.isNotEmpty() && chemist) parts += lc.getString(R.string.rf_chemist_q)
        if (drift != null) parts += lc.getString(R.string.rf_drift, drift.name, drift.stock ?: 0)
        return parts.joinToString(" ")
    }
}
