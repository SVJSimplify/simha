package com.simha.app.monitor

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.simha.app.R
import com.simha.app.SimhaApp
import com.simha.app.data.simhaStore
import com.simha.app.forLang
import com.simha.app.ui.FamilyRefill
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.util.concurrent.TimeUnit

object FamilyWatch {
    private val LAST = stringPreferencesKey("family_watch_last")
    private val LAST_REFILL = stringPreferencesKey("family_watch_refill")

    fun state(alert: String, alertAt: String?, lastOk: String?, now: Long): String {
        if (alert.isNotBlank()) return "help:" + (alertAt ?: "")
        val ok = lastOk?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
        return if (ok == null || now - ok > 24 * 3600_000L) "stale:" + (ok?.let { it / (24 * 3600_000L) } ?: "never") else "ok"
    }

    fun schedule(ctx: Context) {
        val req = PeriodicWorkRequestBuilder<FamilyWatchWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("family_watch", ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork("family_watch")
    }

    suspend fun check(ctx: Context) {
        val sl = (ctx.applicationContext as SimhaApp).sl
        val s = sl.prefs.snap()
        val id = s.personId ?: return
        if (s.role != "caregiver") return
        val st = sl.family.status(id).getOrNull() ?: return
        val now = System.currentTimeMillis()
        val cur = state(st.alert, st.alertAt, st.lastCheckinOk, now)
        val store = ctx.simhaStore.data.first()
        val prev = store[LAST]
        val refill = st.refill.trim()
        val prevRefill = store[LAST_REFILL].orEmpty()
        val lc = ctx.forLang(s.lang)
        val name = st.name.ifBlank { s.personName }.ifBlank { lc.getString(R.string.fh_loved_one) }
        if (refill != prevRefill) {
            ctx.simhaStore.edit { it[LAST_REFILL] = refill }
            if (refill.isNotBlank()) {
                val done = FamilyRefill.names(refill, "done")
                val soon = FamilyRefill.names(refill, "soon")
                val text = if (done.isNotEmpty()) lc.getString(R.string.rf_fam_done, done.joinToString(", "))
                else lc.getString(R.string.rf_fam_soon, soon.joinToString(", "))
                if (done.isNotEmpty() || soon.isNotEmpty()) Notifier.family(lc, name, text, 78)
            }
        }
        if (cur == prev) return
        ctx.simhaStore.edit { it[LAST] = cur }
        if (cur == "ok") return
        val text = lc.getString(if (cur.startsWith("help")) R.string.fw_help else R.string.fw_stale, name)
        Notifier.family(lc, name, text)
    }
}

class FamilyWatchWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        runCatching { FamilyWatch.check(applicationContext) }
        return Result.success()
    }
}
