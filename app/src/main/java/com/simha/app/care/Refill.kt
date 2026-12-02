package com.simha.app.care

import com.simha.app.data.Medicine
import com.simha.app.logic.parseTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class RefillState(
    val stock: Int?,
    val daysLeft: Int?,
    val low: Boolean,
    val asNeeded: Boolean,
    val finished: Boolean = false,
    val perDay: Int = 0,
    val leadDays: Int = Refill.DEFAULT_LEAD,
)

data class RefillItem(val id: String, val name: String, val state: RefillState, val stage: Int)

object Refill {
    const val DEFAULT_LEAD = 2
    const val MIN_LEAD = 1
    const val MAX_LEAD = 7
    const val AS_NEEDED_LOW = 3
    const val STAGE_NONE = 0
    const val STAGE_SOON = 1
    const val STAGE_DONE = 2
    const val MAX_DOSE = 20
    const val DRIFT_EVERY_DAYS = 7
    const val DRIFT_AFTER_DAYS = 14
    const val AFTER_DOSE_MS = 10 * 60_000L
    const val MIN_LEAD_MS = 5 * 60_000L

    val WINDOW_FLOOR: LocalTime = LocalTime.of(6, 0)
    val WINDOW_CEIL: LocalTime = LocalTime.of(21, 0)

    fun lead(v: Int?): Int = (v ?: DEFAULT_LEAD).coerceIn(MIN_LEAD, MAX_LEAD)

    fun pillsPerDose(dose: String): Int {
        val t = Counts.clean(dose)
        if (t.isEmpty()) return 1
        if (Regex("\\d\\s*/\\s*\\d").containsMatchIn(t) || Regex("(?<![a-z])half(?![a-z])|आधा|आधी|సగం|ಅರ್ಧ|பாதி").containsMatchIn(t)) return 1
        Counts.unitCount(t)?.let { return it.coerceIn(1, MAX_DOSE) }
        Regex("^(\\d{1,2})$").find(t)?.let { return it.groupValues[1].toInt().coerceIn(1, MAX_DOSE) }
        return 1
    }

    fun pillsPerDay(dose: String, timesPerDay: Int): Int = pillsPerDose(dose) * timesPerDay.coerceAtLeast(0)

    private val halfRe = Regex("(?<![a-z])half(?![a-z])|(?<!\\d)1\\s*/\\s*2(?!\\d)|आधा|आधी|సగం|(?<![\\p{L}\\p{M}])అర(?![\\p{L}\\p{M}])|ಅರ್ಧ|பாதி|(?<![\\p{L}\\p{M}])அரை(?![\\p{L}\\p{M}])")

    private val mixedHalfRe = Regex("\\d\\s+1\\s*/\\s*2|\\d\\s*(and|&)\\s*(a\\s+)?half|(?<![a-z])(one|two|three|four)\\s+and\\s+(a\\s+)?half|डेढ़|ढाई")

    fun isHalf(dose: String): Boolean {
        val t = dose.lowercase()
        return !mixedHalfRe.containsMatchIn(t) && halfRe.containsMatchIn(t)
    }

    fun halfDays(stock: Int, timesPerDay: Int): Int? = if (timesPerDay <= 0) null else stock.coerceAtLeast(0) * 2 / timesPerDay

    fun consumeHalf(stock: Int, carry: Int): Pair<Int, Int> = if (carry >= 1) consume(stock, 1) to 0 else stock to 1

    fun daysLeft(stock: Int?, pillsPerDay: Int): Int? {
        if (stock == null || pillsPerDay <= 0) return null
        return stock.coerceAtLeast(0) / pillsPerDay
    }

    fun consume(stock: Int, amount: Int): Int = (stock - amount.coerceAtLeast(0)).coerceAtLeast(0)

    fun adjust(stock: Int, delta: Int): Int = (stock + delta).coerceIn(0, Counts.MAX)

    fun state(stock: Int?, dose: String, timesPerDay: Int, asNeeded: Boolean, leadDays: Int?): RefillState {
        val lead = lead(leadDays)
        if (stock == null) return RefillState(null, null, false, asNeeded, false, 0, lead)
        val s = stock.coerceAtLeast(0)
        val perDay = if (asNeeded) 0 else pillsPerDay(dose, timesPerDay)
        val days = if (asNeeded) null else if (isHalf(dose)) halfDays(s, timesPerDay) else daysLeft(s, perDay)
        val finished = s == 0
        val low = finished || if (asNeeded) s <= AS_NEEDED_LOW else (days != null && days <= lead)
        return RefillState(s, days, low, asNeeded, finished, perDay, lead)
    }

    fun stateOf(m: Medicine): RefillState =
        state(m.stock, m.dose, m.times.count { parseTime(it) != null }, m.asNeeded ?: false, m.refillLeadDays)

    fun itemOf(m: Medicine): RefillItem = RefillItem(m.id, m.name, stateOf(m), m.refillStage)

    fun soon(items: List<RefillItem>): List<RefillItem> =
        items.filter { it.state.low && !it.state.finished && it.stage < STAGE_SOON }

    fun finished(items: List<RefillItem>): List<RefillItem> =
        items.filter { it.state.finished && it.stage < STAGE_DONE }

    fun staleStage(item: RefillItem): Boolean = !item.state.low && item.stage != STAGE_NONE

    fun window(morning: LocalTime?, evening: LocalTime?): Pair<LocalTime, LocalTime> {
        val s = (morning ?: LocalTime.of(8, 0)).let { if (it.isBefore(WINDOW_FLOOR)) WINDOW_FLOOR else it }
        val e = (evening ?: LocalTime.of(20, 0)).let { if (it.isAfter(WINDOW_CEIL)) WINDOW_CEIL else it }
        return if (e.isAfter(s)) s to e else s to WINDOW_CEIL
    }

    fun reminderAt(nowMs: Long, zone: ZoneId, medTimes: Collection<String>, start: LocalTime, end: LocalTime): Long {
        val today = java.time.Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        fun at(d: LocalDate, t: LocalTime) = d.atTime(t).atZone(zone).toInstant().toEpochMilli()
        val earliest = nowMs + MIN_LEAD_MS
        val cands = ArrayList<Long>()
        for (d in listOf(today, today.plusDays(1))) {
            medTimes.mapNotNull { parseTime(it) }
                .filter { !it.isBefore(start) && !it.plusMinutes(AFTER_DOSE_MS / 60_000L).isAfter(end) }
                .forEach { t -> cands += at(d, t) + AFTER_DOSE_MS }
        }
        cands.filter { it >= earliest }.minOrNull()?.let { return it }
        return listOf(today, today.plusDays(1)).map { at(it, start) }.first { it >= earliest }
    }

    fun tomorrowMorning(nowMs: Long, zone: ZoneId, start: LocalTime): Long {
        val d = java.time.Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate().plusDays(1)
        return d.atTime(start.plusMinutes(30)).atZone(zone).toInstant().toEpochMilli()
    }

    fun driftDue(stock: Int?, stockAtMs: Long, lastDriftMs: Long, nowMs: Long, missedRecently: Boolean, asNeeded: Boolean): Boolean {
        if (stock == null || stock <= 0) return false
        val day = 86_400_000L
        if (nowMs - lastDriftMs < DRIFT_EVERY_DAYS * day) return false
        if (nowMs - stockAtMs < DRIFT_AFTER_DAYS * day) return false
        return asNeeded || missedRecently
    }

    fun signature(items: List<RefillItem>): String =
        items.filter { it.state.low }.sortedBy { it.id }.joinToString("|") { it.id + ":" + (if (it.state.finished) "d" else "s") }
}
