package com.simha.app.care

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import com.simha.app.agenda.AgendaItem
import com.simha.app.agenda.Rule
import com.simha.app.data.DoseLog
import com.simha.app.data.Medicine
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

@Entity(tableName = "note")
data class NoteEntity(
    @PrimaryKey val id: String,
    val text: String,
    val createdAt: Long,
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM note ORDER BY createdAt DESC")
    fun all(): kotlinx.coroutines.flow.Flow<List<NoteEntity>>

    @Query("SELECT * FROM note ORDER BY createdAt DESC")
    suspend fun list(): List<NoteEntity>

    @Upsert
    suspend fun put(n: NoteEntity)

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun delete(id: String)
}

object Triggers {
    const val PREFIX = "event:"
    const val FAR = 4_102_444_800_000L
    private val meals = mapOf(
        "breakfast" to listOf("breakfast", "nashta", "नाश्ता", "టిఫిన్", "అల్పాహారం", "ತಿಂಡಿ", "ಉಪಾಹಾರ", "காலை உணவு", "டிபன்"),
        "lunch" to listOf("lunch", "दोपहर का खाना", "दोपहर", "మధ్యాహ్న భోజనం", "మధ్యాహ్నం", "ಮಧ್ಯಾಹ್ನದ ಊಟ", "ಮಧ್ಯಾಹ್ನ ಊಟ", "மதிய உணவு", "மதிய சாப்பாடு"),
        "dinner" to listOf("dinner", "supper", "रात का खाना", "రాత్రి భోజనం", "ರಾತ್ರಿ ಊಟ", "இரவு உணவு", "இரவு சாப்பாடு"),
        "any" to listOf("meal", "eating", "food", "khana", "खाना", "खाने", "भोजन", "తిన్న", "భోజన", "ಊಟ", "சாப்பிட்ட", "சாப்பாடு"),
    )

    private val noReply = listOf(
        "no reply", "not reply", "don't reply", "dont reply", "no answer", "not answer", "don't answer", "dont answer", "not respond", "no response", "ignore",
        "जवाब न", "जवाब नहीं", "उत्तर न", "బదులు ఇవ్వక", "జవాబు ఇవ్వక", "స్పందించక", "ಉತ್ತರಿಸದ", "ಉತ್ತರ ಕೊಡದ", "பதில் சொல்லா", "பதில் இல்லை",
    )

    fun clean(s: String): String = s.lowercase().filter { it.isLetterOrDigit() || it == ' ' }.trim().replace(Regex(" +"), " ")

    fun rule(event: String, minutes: Int, medicines: Collection<String>): String? {
        val e = clean(event)
        if (e.isEmpty()) return null
        val m = minutes.coerceIn(0, 720)
        val low = event.lowercase()
        if (noReply.any { low.contains(it) }) return PREFIX + "noreply:any:" + (if (m == 0) 30 else m)
        medicines.map { clean(it) }.filter { it.isNotEmpty() }.firstOrNull { n -> e.contains(n) || n.contains(e) || e.split(' ').any { it.length >= 4 && n.startsWith(it) } }
            ?.let { return PREFIX + "med:" + it + ":" + m }
        val t = event.lowercase()
        for (k in listOf("breakfast", "dinner", "lunch", "any")) {
            if (meals.getValue(k).any { t.contains(it) }) return PREFIX + "meal:" + k + ":" + m
        }
        return null
    }

    data class Parsed(val type: String, val key: String, val minutes: Int)

    fun parse(rule: String): Parsed? {
        if (!rule.startsWith(PREFIX)) return null
        val p = rule.removePrefix(PREFIX).split(":")
        if (p.size < 3) return null
        return Parsed(p[0], p.subList(1, p.size - 1).joinToString(":"), p.last().toIntOrNull() ?: 0)
    }

    fun matches(rule: String, type: String, key: String): Boolean {
        val r = parse(rule) ?: return false
        if (r.type != type) return false
        return when (type) {
            "med" -> clean(key).let { k -> k == r.key || k.contains(r.key) || r.key.contains(k) }
            "meal" -> r.key == "any" || r.key == key
            else -> false
        }
    }

    fun mealOf(text: String, hour: Int): String? {
        val t = text.lowercase()
        if (t.isBlank()) return null
        val window = when (hour) {
            in 5..10 -> "breakfast"
            in 11..16 -> "lunch"
            in 17..23 -> "dinner"
            else -> null
        }
        val named = listOf("breakfast", "lunch", "dinner").filter { k -> meals.getValue(k).any { t.contains(it) } }
        if (named.isEmpty()) return window ?: "any"
        return when {
            window == null -> named.last()
            window in named -> window
            else -> null
        }
    }

    fun spoken(rule: String): String {
        val r = parse(rule) ?: return rule
        if (r.type == "noreply") return "if no reply within " + r.minutes + " min"
        val what = if (r.type == "med") "taking " + r.key else if (r.key == "any") "a meal" else r.key
        return "after " + what + if (r.minutes > 0) " (+" + r.minutes + " min)" else ""
    }

    suspend fun fire(store: TaskStore, type: String, key: String, now: Long): List<AgendaItem> {
        val hits = store.active().filter { it.rule.startsWith(PREFIX) && matches(it.rule, type, key) }
        val tasks = Tasks(store, clock = { now })
        return hits.map { h ->
            val mins = parse(h.rule)?.minutes ?: 0
            tasks.createAt("reminder", h.what, now + maxOf(1, mins) * 60_000L)
        }
    }
}

object Routines {
    data class Drift(val medicine: String, val time: String, val lateMinutes: Int)

    const val HINT_EVERY_MS = 14 * 24 * 3_600_000L

    fun hintDue(lastAt: Long, now: Long): Boolean = lastAt <= 0L || now - lastAt >= HINT_EVERY_MS

    fun drift(meds: List<Medicine>, logs: List<DoseLog>, zone: ZoneId): List<Drift> = meds.filter { it.active }.flatMap { m ->
        m.times.mapNotNull { t ->
            val lt = runCatching { LocalTime.parse(t.trim()) }.getOrNull() ?: return@mapNotNull null
            val late = logs.filter { l ->
                l.medicineId == m.id && l.status == "taken" && l.createdAt > 0 &&
                    Instant.ofEpochMilli(l.scheduledAt).atZone(zone).toLocalTime().let { it.hour == lt.hour && it.minute == lt.minute }
            }.map { (it.createdAt - it.scheduledAt) / 60_000L }
            if (late.size < 4) return@mapNotNull null
            val med = late.sorted()[late.size / 2]
            if (kotlin.math.abs(med) < 45) null else Drift(m.name, "%02d:%02d".format(lt.hour, lt.minute), med.toInt())
        }
    }
}

object Briefing {
    private fun hm(ms: Long, zone: ZoneId): String = Instant.ofEpochMilli(ms).atZone(zone).toLocalTime().let { "%02d:%02d".format(it.hour, it.minute) }

    fun morning(agenda: List<AgendaItem>, meds: List<Medicine>, now: ZonedDateTime): String? {
        val end = now.toLocalDate().plusDays(1).atStartOfDay(now.zone).toInstant().toEpochMilli()
        val ms = now.toInstant().toEpochMilli()
        val parts = ArrayList<String>()
        val appts = agenda.filter { it.active && it.kind == "appointment" && it.date == now.toLocalDate().toString() }.sortedBy { it.time }
        if (appts.isNotEmpty()) parts += "Appointments today: " + appts.joinToString("; ") { it.what + " at " + it.time } + "."
        val rems = agenda.filter { it.active && it.kind != "followup" && it.kind != "noreply" && it.kind != "appointment" && !it.rule.startsWith(Triggers.PREFIX) && it.nextAt in ms until end }.sortedBy { it.nextAt }
        if (rems.isNotEmpty()) parts += "Reminders today: " + rems.joinToString("; ") { it.what.ifBlank { "alarm" } + " at " + hm(it.nextAt, now.zone) } + "."
        val doses = meds.filter { it.active }.flatMap { m -> m.times.map { m.name to it } }.sortedBy { it.second }
        if (doses.isNotEmpty()) parts += "Medicines today: " + doses.joinToString("; ") { it.first + " at " + it.second } + "."
        if (parts.isEmpty()) return null
        return "Morning plan, share it briefly and warmly in two or three sentences: " + parts.joinToString(" ")
    }

    fun evening(agenda: List<AgendaItem>, meds: List<Medicine>, logs: List<DoseLog>, now: ZonedDateTime): String? {
        val parts = ArrayList<String>()
        val nowMs = now.toInstant().toEpochMilli()
        val day = now.toLocalDate()
        val missed = meds.filter { it.active }.flatMap { m ->
            m.times.mapNotNull { t -> runCatching { LocalTime.parse(t.trim()) }.getOrNull()?.let { m to it } }
        }.filter { (m, t) ->
            val at = day.atTime(t).atZone(now.zone).toInstant().toEpochMilli()
            at < nowMs - 30 * 60_000L && logs.none { it.medicineId == m.id && kotlin.math.abs(it.scheduledAt - at) < 90 * 60_000L && it.status == "taken" }
        }
        if (missed.isNotEmpty()) parts += "Medicines not marked taken today: " + missed.joinToString("; ") { it.first.name + " at " + "%02d:%02d".format(it.second.hour, it.second.minute) } + ". Ask gently, once."
        val tomorrow = agenda.filter { it.active && it.kind == "appointment" && it.date == day.plusDays(1).toString() }.sortedBy { it.time }
        if (tomorrow.isNotEmpty()) parts += "Tomorrow: " + tomorrow.joinToString("; ") { it.what + " at " + it.time } + "."
        if (parts.isEmpty()) return null
        return "Evening wrap-up, in two or three short sentences: " + parts.joinToString(" ")
    }
}

object Appointments {
    fun item(what: String, date: LocalDate, time: LocalTime, leadMinutes: Int, zone: ZoneId, now: Long): AgendaItem? {
        val at = date.atTime(time).atZone(zone).toInstant().toEpochMilli()
        if (at <= now) return null
        val remind = maxOf(now + 60_000L, at - leadMinutes.coerceIn(0, 2880) * 60_000L)
        return AgendaItem(UUID.randomUUID().toString(), "appointment", what, "%02d:%02d".format(time.hour, time.minute), Rule.ONCE, date.toString(), remind, true, now)
    }
}
