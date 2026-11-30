package com.simha.app.care

import android.content.Context
import com.simha.app.Actions
import com.simha.app.R
import com.simha.app.ServiceLocator
import com.simha.app.data.Medicine
import com.simha.app.data.jo
import com.simha.app.intent.Offer
import com.simha.app.logic.parseTime
import com.simha.app.wake.Wake
import kotlinx.coroutines.flow.first
import java.time.ZoneId
import kotlin.math.abs

class StockFlow(private val app: Context, private val sl: ServiceLocator) {
    private sealed interface St {
        data class AskName(val cmd: StockCmd) : St
        data class AskCount(val med: Medicine) : St
        data class Confirm(val med: Medicine, val newStock: Int, val delta: Int?, val guessed: Boolean) : St
    }

    private var st: St? = null
    private var at = 0L

    fun clear() {
        st = null
    }

    fun active(): Boolean = st != null && System.currentTimeMillis() - at < TTL_MS

    private fun go(s: St?) {
        st = s
        at = System.currentTimeMillis()
    }

    suspend fun handle(text: String, lc: Context, dueNow: suspend () -> Boolean): String? {
        val now = System.currentTimeMillis()
        val meds = sl.guardian.medicines().first().filter { it.active }
        if (meds.isEmpty()) {
            st = null
            return null
        }
        RefillStore.offer(app, now)?.let { o -> offerReply(o, text, meds, lc, now)?.let { return it } }
        val s = st?.takeIf { now - at < TTL_MS }
        st = null
        if (s != null) {
            if (Slots.isCancel(text)) return lc.getString(R.string.cf_cancelled)
            step(s, text, meds, lc)?.let { return it }
        }
        return fresh(text, meds, lc, dueNow)
    }

    private suspend fun fresh(text: String, meds: List<Medicine>, lc: Context, dueNow: suspend () -> Boolean): String? {
        val cmd = Counts.parse(text, meds.map { it.name }) ?: return null
        if (cmd is StockCmd.Delta && cmd.took && cmd.name == null && dueNow()) return null
        val med = cmd.name?.let { n -> meds.firstOrNull { it.name.equals(n, true) } } ?: meds.singleOrNull()
        if (med == null) {
            go(St.AskName(cmd))
            return lc.getString(R.string.rf_ask_name)
        }
        return begin(cmd, med, lc)
    }

    private fun begin(cmd: StockCmd, med: Medicine, lc: Context): String = when (cmd) {
        is StockCmd.Have -> confirm(med, cmd.count, null, cmd.guessedPack, lc)
        is StockCmd.Bought -> {
            go(St.AskCount(med))
            lc.getString(R.string.rf_ask_count, med.name)
        }
        is StockCmd.Delta -> {
            val s = med.stock
            if (s == null) {
                go(St.AskCount(med))
                lc.getString(R.string.rf_ask_now, med.name)
            } else confirm(med, Refill.adjust(s, cmd.delta), cmd.delta, false, lc)
        }
    }

    private fun confirm(med: Medicine, n: Int, delta: Int?, guessed: Boolean, lc: Context): String {
        go(St.Confirm(med, n, delta, guessed))
        val q = when {
            delta != null && n != 0 -> lc.getString(R.string.rf_confirm_delta, med.name, abs(delta), n)
            n == 0 -> lc.getString(R.string.rf_confirm_zero, med.name)
            else -> lc.getString(R.string.rf_confirm, med.name, n)
        }
        return if (guessed) q + " " + lc.getString(R.string.rf_strip_note, Counts.DEFAULT_STRIP) else q
    }

    private suspend fun step(s: St, text: String, meds: List<Medicine>, lc: Context): String? = when (s) {
        is St.Confirm -> {
            val a = Offer.answer(text)
            val num = Counts.number(text)
            when {
                a == true -> apply(s.med, s.newStock, lc)
                num != null -> confirm(s.med, num, null, false, lc)
                a == false -> lc.getString(R.string.rf_not_saved)
                else -> null
            }
        }
        is St.AskName -> Counts.matchName(text, meds.map { it.name })?.let { n -> meds.firstOrNull { it.name == n }?.let { begin(s.cmd, it, lc) } }
        is St.AskCount -> Counts.number(text)?.let { confirm(s.med, it, null, false, lc) }
    }

    private suspend fun apply(med: Medicine, n: Int, lc: Context): String {
        sl.guardian.saveMedicine(med.copy(stock = n))
        sl.guardian.confirmStock(med.id)
        sl.repo.audit("stock_set", jo("id" to med.id))
        return lc.getString(R.string.rf_saved, med.name, n)
    }

    private suspend fun offerReply(o: RefillStore.Offer, text: String, meds: List<Medicine>, lc: Context, now: Long): String? {
        val a = Offer.answer(text)
        val names = o.ids.mapNotNull { id -> meds.firstOrNull { it.id == id }?.name }
        when (o.kind) {
            "remind" -> {
                if (a == null) return null
                if (!a) {
                    RefillStore.clearOffer(app)
                    return lc.getString(R.string.rf_no_remind)
                }
                val ui = Wake.ui(app)
                val (ws, _) = Refill.window(parseTime(ui.morning), parseTime(ui.evening))
                Wake.scheduleFollowUp(app, Refill.tomorrowMorning(now, ZoneId.systemDefault(), ws), lc.getString(R.string.rf_buy_today, names.joinToString(", ")))
                sl.repo.audit("refill_remind_set", jo("count" to names.size))
                val yes = lc.getString(R.string.rf_yes_remind)
                return if (RefillWatch.chemist(sl) != null) {
                    RefillStore.setOffer(app, "chemist", o.ids, now, now + CHEMIST_MS)
                    yes + " " + lc.getString(R.string.rf_chemist_q)
                } else {
                    RefillStore.clearOffer(app)
                    yes
                }
            }
            "chemist" -> {
                if (a == null) return null
                RefillStore.clearOffer(app)
                if (!a) return lc.getString(R.string.rf_ok)
                val c = RefillWatch.chemist(sl) ?: return lc.getString(R.string.rf_ok)
                sl.repo.audit("refill_chemist_dial", jo("ok" to Actions.dial(app, c.second)))
                return lc.getString(R.string.rf_chemist_open)
            }
            "drift" -> {
                val med = meds.firstOrNull { it.id == o.ids.firstOrNull() } ?: return null
                val num = Counts.number(text)
                RefillStore.clearOffer(app)
                return when {
                    num != null -> confirm(med, num, null, false, lc)
                    a == true -> {
                        sl.guardian.confirmStock(med.id)
                        lc.getString(R.string.rf_drift_ok)
                    }
                    a == false -> {
                        go(St.AskCount(med))
                        lc.getString(R.string.rf_ask_now, med.name)
                    }
                    else -> null
                }
            }
        }
        return null
    }

    companion object {
        private const val TTL_MS = 120_000L
        private const val CHEMIST_MS = 10 * 60_000L
    }
}
