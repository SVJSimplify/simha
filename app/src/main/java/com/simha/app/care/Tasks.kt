package com.simha.app.care

import com.simha.app.agenda.AgendaDao
import com.simha.app.agenda.AgendaItem
import com.simha.app.agenda.Recur
import com.simha.app.agenda.Rule
import com.simha.app.intent.Parser
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

interface TaskStore {
    suspend fun active(): List<AgendaItem>
    suspend fun get(id: String): AgendaItem?
    suspend fun put(a: AgendaItem)
}

class DaoTaskStore(private val d: AgendaDao) : TaskStore {
    override suspend fun active(): List<AgendaItem> = d.active()
    override suspend fun get(id: String): AgendaItem? = d.get(id)
    override suspend fun put(a: AgendaItem) = d.put(a)
}

sealed interface Pick {
    data class One(val item: AgendaItem) : Pick
    data class Many(val items: List<AgendaItem>) : Pick
    data object None : Pick
}

object TaskResolver {
    private val pronouns = setOf(
        "it", "that", "this", "last", "same", "previous", "latest", "new", "just", "i", "we", "you", "made", "added", "created", "put", "now", "earlier",
        "वो", "वह", "उसे", "उसको", "इसे", "इसको", "यह", "ये", "वही", "पिछला", "पिछली",
        "అది", "దాన్ని", "దానిని", "ఇది", "దీన్ని", "అదే", "ఇందాక",
        "ಅದು", "ಅದನ್ನು", "ಇದು", "ಇದನ್ನು", "ಅದೇ",
        "அது", "அதை", "இது", "இதை", "அதே",
    )
    private val stop = setOf(
        "the", "one", "ones", "my", "reminder", "reminders", "alarm", "alarms", "for", "to", "at", "a", "an", "of", "please",
        "remind", "me", "about", "change", "move", "cancel", "delete", "remove", "set", "and", "on", "in", "today", "tomorrow",
        "wala", "vala", "wali", "vali", "वाला", "वाली", "वाले", "रिमाइंडर", "अलार्म", "రిమైండర్", "అలారం", "ರಿಮೈಂಡರ್", "ಅಲಾರಂ", "ரிமைண்டர்", "அலாரம்",
    )
    private val hex = Regex("^[0-9a-f]{4,}$")

    fun ref(id: String): String = id.filter { it.isLetterOrDigit() }.take(6).lowercase()

    fun tokens(s: String): List<String> =
        s.lowercase().split(Regex("[^\\p{L}\\p{M}\\p{N}]+")).filter { it.length >= 3 && it !in stop && it !in pronouns }

    private fun overlap(q: List<String>, w: List<String>): Int =
        q.count { a -> w.any { b -> a == b || (a.length >= 4 && b.startsWith(a)) || (b.length >= 4 && a.startsWith(b)) } }

    private fun sameClock(a: String, b: String): Boolean {
        val x = runCatching { LocalTime.parse(a) }.getOrNull() ?: return false
        val y = runCatching { LocalTime.parse(b) }.getOrNull() ?: return false
        return x.minute == y.minute && x.hour % 12 == y.hour % 12
    }

    private val loneOne = Regex("(?<![\\p{L}\\p{M}])ones?(?![\\p{L}\\p{M}])(?!\\s*(o'clock|oclock|am|pm|baje|बजे))")
    private val oneRef = Regex("(?<![\\p{L}\\p{M}])(the|that|this|which|last) one(?![\\p{L}\\p{M}])")

    private fun bare(recent: List<String>, items: List<AgendaItem>): Pick {
        recent.firstNotNullOfOrNull { id -> items.firstOrNull { it.id == id } }?.let { return Pick.One(it) }
        return if (items.size == 1) Pick.One(items[0]) else Pick.Many(items.take(5))
    }

    fun resolve(raw: String, items: List<AgendaItem>, recent: List<String>, now: LocalTime): Pick {
        if (items.isEmpty()) return Pick.None
        val q = raw.trim().lowercase().trimEnd('.', '?', '!', '।').replace(Regex("^ref[\\s:#-]+"), "").trim()
        items.firstOrNull { it.id.lowercase() == q }?.let { return Pick.One(it) }
        if (hex.matches(q) && q.any { it.isDigit() } && q.any { it in 'a'..'f' }) {
            val byRef = items.filter { ref(it.id).startsWith(q.take(6)) }
            return when (byRef.size) {
                0 -> Pick.None
                1 -> Pick.One(byRef[0])
                else -> Pick.Many(byRef.take(5))
            }
        }
        val words = q.split(Regex("[^\\p{L}\\p{M}\\p{N}]+")).filter { it.isNotBlank() }
        if (words.isEmpty() || words.all { it in pronouns || it in stop }) return bare(recent, items)
        val tq = loneOne.replace(oneRef.replace(q, " "), " ")
        var c = items
        var byTime = false
        val hasDigit = Clock.normalize(tq).any { it.isDigit() } || tq.contains("noon") || tq.contains("midnight")
        val times = if (hasDigit) runCatching { Clock.resolveAll(tq, now) }.getOrDefault(emptyList()) else emptyList()
        if (times.isNotEmpty()) {
            val exact = c.filter { it.time in times }
            val loose = if (exact.isEmpty()) c.filter { a -> times.any { sameClock(it, a.time) } } else exact
            if (loose.isNotEmpty()) {
                c = loose
                byTime = true
            }
        }
        val qt = tokens(q).filter { t -> t.none { it.isDigit() } }
        if (qt.isEmpty() && times.isEmpty()) return bare(recent, items)
        var byWords = false
        if (qt.isNotEmpty()) {
            val scored = c.map { it to overlap(qt, tokens(it.what)) }
            val best = scored.maxOf { it.second }
            if (best > 0) {
                c = scored.filter { it.second == best }.map { it.first }
                byWords = true
            } else if (byTime) {
                val wide = items.map { it to overlap(qt, tokens(it.what)) }
                val top = wide.maxOf { it.second }
                if (top > 0) return Pick.Many((c + wide.filter { it.second == top }.map { it.first }).distinct().take(5))
            }
        }
        if (!byTime && !byWords) return Pick.None
        return if (c.size == 1) Pick.One(c[0]) else Pick.Many(c.take(5))
    }
}

object Repeat {
    private val once = listOf("once", "one time", "only once", "no repeat", "not repeat", "ek baar", "एक बार", "ఒక్కసారి", "ಒಮ್ಮೆ", "ஒரு முறை")
    private val perDay = Regex("(?<![a-z])(a|per|each) day(?![a-z])|once daily|twice daily|twice a day|दिन में\\s*(एक|दो|तीन|चार|\\d)\\s*बार|రోజుకు|ದಿನಕ್ಕೆ|நாளுக்கு|ஒரு நாளைக்கு")
    private val longer = Regex("(?<![a-z])(week|weekly|month|year|fortnight)|हफ्ते|हफ़्ते|सप्ताह|महीने|వారం|వారానికి|నెల|ವಾರ|ತಿಂಗಳ|வாரம்|வாரத்துக்கு|மாதம்")
    private val today = Regex("(?<![a-z])(today|aaj)(?![a-z])|आज|ఈరోజు|ఈ రోజు|ఇవాళ|ಇಂದು|ಇವತ್ತು|இன்று")

    fun parse(words: String?, now: ZonedDateTime): Pair<String, String>? {
        val t = words?.trim()?.lowercase()?.ifEmpty { null } ?: return null
        if (perDay.containsMatchIn(t)) return Rule.DAILY to ""
        val w = Parser.whenOf(Clock.normalize(t), now)
        if (w.rule != Rule.ONCE || w.date.isNotBlank()) return w.rule to w.date
        if (longer.containsMatchIn(t)) return null
        if (today.containsMatchIn(t)) return Rule.ONCE to now.toLocalDate().toString()
        return if (once.any { t.contains(it) }) Rule.ONCE to "" else null
    }

    fun timeRef(date: String, now: ZonedDateTime): LocalTime =
        if (date.isNotBlank() && date != now.toLocalDate().toString()) LocalTime.MIDNIGHT else now.toLocalTime()

    fun spoken(rule: String, date: String): String = when {
        rule.startsWith(Triggers.PREFIX) -> Triggers.spoken(rule)
        rule == Rule.ONCE -> if (date.isBlank()) "once" else "once on $date"
        rule == Rule.DAILY -> "every day"
        rule == Rule.WEEKDAYS -> "weekdays"
        rule.startsWith("days:") -> "every " + rule.removePrefix("days:").split(",").mapNotNull { it.trim().toIntOrNull()?.takeIf { d -> d in 1..7 } }
            .joinToString(", ") { java.time.DayOfWeek.of(it).name.lowercase().replaceFirstChar { c -> c.uppercase() } }
        rule.startsWith("hours:") -> "every " + rule.removePrefix("hours:") + " hours"
        rule.startsWith("monthly:") -> "every month on day " + rule.removePrefix("monthly:")
        else -> rule
    }
}

class Tasks(
    private val store: TaskStore,
    private val zone: () -> ZoneId = { ZoneId.systemDefault() },
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    private val recentIds = ArrayDeque<String>()

    val recent: List<String> get() = recentIds.toList()

    fun touch(id: String) {
        recentIds.remove(id)
        recentIds.addFirst(id)
        while (recentIds.size > 3) recentIds.removeLast()
    }

    fun restoreRecent(ids: List<String>) {
        recentIds.clear()
        ids.take(3).forEach { recentIds.addLast(it) }
    }

    fun now(): ZonedDateTime = Instant.ofEpochMilli(clock()).atZone(zone())

    private fun onceDate(t: LocalTime, now: ZonedDateTime): String {
        val today = now.toLocalDate()
        return if (t.isAfter(now.toLocalTime())) today.toString() else today.plusDays(1).toString()
    }

    suspend fun create(kind: String, what: String, time: String, rule: String = Rule.ONCE, date: String = ""): AgendaItem? {
        val t = runCatching { LocalTime.parse(time) }.getOrNull() ?: return null
        val now = now()
        val d = if (rule == Rule.ONCE && date.isBlank()) onceDate(t, now) else date
        val created = clock()
        val next = Recur.next(rule, time, d, created, now) ?: return null
        val a = AgendaItem(UUID.randomUUID().toString(), kind, what, "%02d:%02d".format(t.hour, t.minute), rule, d, next.toInstant().toEpochMilli(), true, created)
        store.put(a)
        touch(a.id)
        return a
    }

    suspend fun createAt(kind: String, what: String, at: Long): AgendaItem {
        val z = Instant.ofEpochMilli(at).atZone(zone())
        val dup = store.active().firstOrNull { it.kind == kind && it.what == what && kotlin.math.abs(it.nextAt - at) < 30 * 60_000L }
        val a = dup?.copy(nextAt = at, time = "%02d:%02d".format(z.hour, z.minute), date = z.toLocalDate().toString())
            ?: AgendaItem(UUID.randomUUID().toString(), kind, what, "%02d:%02d".format(z.hour, z.minute), Rule.ONCE, z.toLocalDate().toString(), at, true, clock())
        store.put(a)
        return a
    }

    suspend fun visible(): List<AgendaItem> = store.active().filter { it.kind != "followup" && it.kind != "noreply" }.sortedBy { it.nextAt }

    suspend fun pick(ref: String): Pick = TaskResolver.resolve(ref, visible(), recent, now().toLocalTime())

    suspend fun update(a: AgendaItem, what: String?, time: String?, rule: Pair<String, String>?): AgendaItem? {
        if (a.rule.startsWith(Triggers.PREFIX) && rule == null) {
            val n = a.copy(what = what?.ifBlank { null } ?: a.what, active = true)
            store.put(n)
            touch(n.id)
            return n
        }
        val now = now()
        val nt = time ?: a.time
        val lt = runCatching { LocalTime.parse(nt) }.getOrNull() ?: return null
        val nr = rule?.first ?: a.rule
        val d = when {
            nr != Rule.ONCE -> rule?.second ?: a.date
            rule != null && rule.second.isNotBlank() -> rule.second
            else -> {
                val keep = if (a.rule == Rule.ONCE) runCatching { LocalDate.parse(a.date) }.getOrNull() else null
                if (keep != null && keep.atTime(lt).atZone(now.zone).isAfter(now)) a.date else onceDate(lt, now)
            }
        }
        val next = Recur.next(nr, nt, d, a.createdAt, now) ?: return null
        val nextAt = if (a.kind == "appointment") {
            val oldAt = runCatching { LocalDate.parse(a.date).atTime(LocalTime.parse(a.time)).atZone(now.zone).toInstant().toEpochMilli() }.getOrNull()
            val lead = oldAt?.let { (it - a.nextAt).coerceAtLeast(0L) } ?: 0L
            maxOf(clock() + 60_000L, next.toInstant().toEpochMilli() - lead)
        } else next.toInstant().toEpochMilli()
        val n = a.copy(what = what?.ifBlank { null } ?: a.what, time = "%02d:%02d".format(lt.hour, lt.minute), rule = nr, date = d, nextAt = nextAt, active = true)
        store.put(n)
        touch(n.id)
        return n
    }

    suspend fun cancel(a: AgendaItem): AgendaItem {
        val n = a.copy(active = false)
        store.put(n)
        recentIds.remove(a.id)
        return n
    }

    suspend fun restore(a: AgendaItem) {
        store.put(a)
        touch(a.id)
    }

    fun line(a: AgendaItem): String {
        val next = Instant.ofEpochMilli(a.nextAt).atZone(zone())
        val day = when (next.toLocalDate()) {
            now().toLocalDate() -> "today"
            now().toLocalDate().plusDays(1) -> "tomorrow"
            else -> next.dayOfWeek.name.lowercase().take(3) + " " + next.toLocalDate()
        }
        val what = a.what.ifBlank { if (a.kind == "alarm") "alarm" else "reminder" }
        if (a.rule.startsWith(Triggers.PREFIX)) return "ref " + TaskResolver.ref(a.id) + ": " + what + " (" + a.kind + "), " + Triggers.spoken(a.rule)
        if (a.kind == "appointment") return "ref " + TaskResolver.ref(a.id) + ": " + what + " (appointment) on " + a.date + " at " + a.time + ", reminder " + day + " at " + "%02d:%02d".format(next.hour, next.minute)
        return "ref " + TaskResolver.ref(a.id) + ": " + what + " (" + a.kind + "), " + a.time + ", " + Repeat.spoken(a.rule, a.date) + ", next " + day
    }
}
