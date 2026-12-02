package com.simha.app.care

import android.content.Context
import com.simha.app.R
import com.simha.app.ServiceLocator
import com.simha.app.data.Medicine
import com.simha.app.data.Weather
import com.simha.app.data.jo
import com.simha.app.llm.DiaryMerge
import com.simha.app.logic.FirstAid
import com.simha.app.wake.Wake
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.UUID

class CareEngine(private val app: Context, private val sl: ServiceLocator) {
    val forms = FormStack()
    val tasks = Tasks(DaoTaskStore(sl.agenda))
    private var reAsk: String? = null
    private val heard = ArrayDeque<Pair<Long, String>>()

    fun heard(text: String, at: Long = System.currentTimeMillis()) {
        heard.addLast(at to text)
        while (heard.size > 4) heard.removeFirst()
    }

    private fun recentTime(now: LocalTime): String? {
        val cut = System.currentTimeMillis() - 5 * 60_000L
        return heard.reversed().filter { it.first >= cut }.firstNotNullOfOrNull { (_, t) -> Clock.resolveAll(t, now).takeIf { it.isNotEmpty() }?.joinToString(",") }
    }
    private val said = mutableListOf<String>()
    private val flags = mutableSetOf<Flag>()
    var urgent = false
        private set
    var asked = false
        private set

    init {
        forms.import(CareStore.forms(app))
        tasks.restoreRecent(CareStore.recent(app))
    }

    suspend fun mealEaten(text: String) {
        val meal = Triggers.mealOf(text, LocalTime.now().hour) ?: return
        if (Triggers.fire(DaoTaskStore(sl.agenda), "meal", meal, System.currentTimeMillis()).isNotEmpty()) Wake.scheduleAll(app)
    }

    fun saveState() {
        CareStore.saveForms(app, forms.export())
        CareStore.saveRecent(app, tasks.recent)
    }

    fun newTurn() {
        said.clear()
        urgent = false
        asked = false
    }

    fun reset() {
        forms.clear()
        said.clear()
        flags.clear()
        urgent = false
        saveState()
    }

    fun reply(): String? = said.joinToString(" ").ifBlank { null }

    fun openFormTypes(): Set<TaskType> = forms.forms.map { it.type }.toSet()

    private fun openFormLines(): List<String> = forms.forms.map { f ->
        f.type.key + " " + f.slots.entries.joinToString(", ") { it.key + "=" + it.value } + " (still needs " + (f.missing() ?: "nothing") + ")"
    }

    private fun JsonObject.s(k: String): String? = this[k]?.jsonPrimitive?.contentOrNull?.trim()?.ifEmpty { null }

    suspend fun note(args: JsonObject, lc: Context): String {
        val type = TaskType.of(args.s("type")?.lowercase() ?: "") ?: return err("type must be medicine, reminder, symptom or intake")
        val slots = mutableMapOf<String, String>()
        listOf("name", "dose", "what", "since", "severity", "kind", "amount", "repeat").forEach { k -> args.s(k)?.let { slots[k] = it.take(120) } }
        val zNow = tasks.now()
        val rep = if (type == TaskType.Reminder) Repeat.parse(listOfNotNull(args.s("repeat"), args.s("time")).joinToString(" "), zNow) else null
        if (type == TaskType.Reminder && !args.s("repeat").isNullOrBlank() && rep == null) {
            return err("Could not understand how often. Ask the person: once, every day, weekdays, which days, or every few hours? Then call note_task again with that repeat.")
        }
        val now = Repeat.timeRef(rep?.second ?: "", zNow)
        args.s("time")?.let { raw -> Clock.resolveAll(raw, now).takeIf { it.isNotEmpty() }?.let { slots["time"] = it.joinToString(",") } }
        if ((type == TaskType.Reminder || type == TaskType.Medicine) && slots["time"] == null && forms.forms.none { it.type == type && !it.slots["time"].isNullOrBlank() }) recentTime(now)?.let { slots["time"] = it }
        slots["kind"]?.let { slots["kind"] = it.lowercase() }
        rep?.let { (rule, date) ->
            slots["rule"] = rule
            if (date.isNotBlank()) slots["date"] = date
        }
        forms.offer(type, slots)
        return process(lc)
    }

    fun hasPending(): Boolean = forms.pending() != null

    suspend fun fillPending(text: String, lc: Context): String? {
        val (type, slot) = forms.pending() ?: return null
        if (Slots.isCancel(text)) {
            forms.clear()
            newTurn()
            return lc.getString(R.string.cf_cancelled).also { said += it }
        }
        if (Slots.otherIntent(text, type)) return null
        val zNow = tasks.now()
        val rep = if (type == TaskType.Reminder && slot == "time") Repeat.parse(text, zNow) else null
        val date = rep?.second?.ifBlank { null } ?: forms.forms.firstOrNull { it.type == type }?.slots?.get("date") ?: ""
        val v = Slots.value(slot, text, if (slot == "time") Repeat.timeRef(date, zNow) else zNow.toLocalTime()) ?: return null
        newTurn()
        val add = mutableMapOf(slot to v)
        rep?.let { (rule, d) ->
            add["rule"] = rule
            if (d.isNotBlank()) add["date"] = d
        }
        forms.offer(type, add)
        process(lc)
        return reply()
    }

    private suspend fun process(lc: Context): String {
        val done = mutableListOf<String>()
        var ask: String? = null
        reAsk = null
        for (step in forms.drain()) {
            when (step) {
                is Step.Done -> execute(step.form, lc).takeIf { it.isNotBlank() }?.let { done += it }
                is Step.Ask -> ask = question(step.form.type, step.slot, lc).also { said += it; asked = true }
            }
        }
        if (ask == null) reAsk?.let { q ->
            ask = q
            said += q
            asked = true
        }
        reAsk = null
        saveState()
        return buildJsonObject {
            put("status", if (ask == null) "saved" else "need_more")
            if (done.isNotEmpty()) put("done", done.joinToString(" "))
            ask?.let { put("ask", it) }
            put("instruction", if (ask == null) "Saved. Confirm it in a few words only if you are replying." else "If you reply, ask exactly this question and nothing else.")
        }.toString()
    }

    private fun err(m: String) = buildJsonObject { put("error", m) }.toString()

    private fun question(t: TaskType, slot: String, lc: Context): String = lc.getString(
        when (t to slot) {
            TaskType.Medicine to "name" -> R.string.cf_ask_med_name
            TaskType.Medicine to "time" -> R.string.cf_ask_med_time
            TaskType.Reminder to "what" -> R.string.cf_ask_rem_what
            TaskType.Reminder to "time" -> R.string.cf_ask_rem_time
            TaskType.Symptom to "since" -> R.string.cf_ask_sym_since
            TaskType.Symptom to "severity" -> R.string.cf_ask_sym_sev
            else -> R.string.cf_ask_amount
        }
    )

    private fun show(hhmm: String, lang: String): String {
        val t = LocalTime.parse(hhmm)
        return runCatching { t.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.forLanguageTag(lang))) }.getOrDefault(hhmm)
    }

    private suspend fun facts(): CareFacts {
        val p = sl.repo.profileNow()
        val meds = sl.guardian.medicines().first().joinToString(", ") { it.name }
        val yPain = sl.guardian.diaryFor(LocalDate.now().minusDays(1))?.sig?.pain?.values?.maxOrNull()
        val heat = runCatching { Weather.isHeatDay(app) }.getOrDefault(false)
        return CareFacts(p.conditions, p.medicines + ", " + meds, heat, LocalTime.now().hour, yPain?.let { it * 2 })
    }

    private suspend fun execute(f: Form, lc: Context): String {
        val lang = sl.prefs.snap().lang
        val s = f.slots
        return when (f.type) {
            TaskType.Medicine -> {
                val name = s["name"]!!.trim()
                val newTimes = s["time"]!!.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val time = newTimes.joinToString(", ") { show(it, lang) }
                val g = sl.guardian
                val old = g.medicines().first().firstOrNull { it.name.equals(name, true) }
                val times = ((old?.times ?: emptyList()) + newTimes).distinct().sorted()
                g.saveMedicine(
                    old?.let { o -> o.copy(dose = s["dose"] ?: o.dose, times = times, active = true) }
                        ?: Medicine(UUID.randomUUID().toString(), name, s["dose"] ?: "", times, null, true)
                )
                Wake.scheduleAll(app)
                heard.clear()
                sl.graph.upsert(NodeType.Medicine, name, 2)
                said += lc.getString(R.string.cf_done_med, name, time)
                allergyClash(name)?.let { said += lc.getString(R.string.cf_allergy, name, it) }
                "Medicine $name saved at $time with a reminder."
            }
            TaskType.Reminder -> {
                val what = Phrase.clean(s["what"]!!)
                val rule = s["rule"] ?: com.simha.app.agenda.Rule.ONCE
                val date = s["date"] ?: ""
                val made = s["time"]!!.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().mapNotNull { tasks.create("reminder", what, it, rule, date) }
                if (made.isEmpty()) {
                    forms.offer(TaskType.Reminder, s.filterKeys { it != "time" && it != "date" })
                    reAsk = lc.getString(R.string.cf_ask_rem_time)
                    return ""
                }
                com.simha.app.phone.Journal.push(com.simha.app.phone.Undoable("reminder") {
                    made.forEach { sl.agenda.put(it.copy(active = false)) }
                    Wake.scheduleAll(app)
                    true
                })
                Wake.scheduleAll(app)
                heard.clear()
                sl.repo.audit("reminder_set", jo("at" to made.joinToString(",") { it.time }, "rule" to rule))
                val times = made.joinToString(", ") { show(it.time, lang) }
                said += lc.getString(R.string.cf_done_rem, what.replaceFirstChar { it.titlecase() }, times + com.simha.app.intent.Runner(app, sl).rulePhrase(rule, made.first().date, lc, lang))
                if (rule == com.simha.app.agenda.Rule.ONCE && s["date"].isNullOrBlank() && Phrase.isHabit(what)) said += lc.getString(R.string.cf_rem_once_hint)
                "Reminder saved: " + made.joinToString("; ") { tasks.line(it) } + "."
            }
            TaskType.Symptom -> {
                val what = s["what"]!!
                val detail = what + " " + (s["severity"] ?: "")
                sl.repo.logEvent("help", jo("kind" to "symptom", "text" to what, "since" to s["since"], "severity" to s["severity"]))
                val c = sl.graph.upsert(NodeType.Concern, what, 3)
                val n = sl.graph.upsert(NodeType.Event, "felt $what on " + LocalDate.now(), 1)
                sl.graph.link(c, "noted_on", n)
                val sit = FirstAid.match(detail)
                if (sit != null && FirstAid.dangerous(sit, detail)) urgent = true
                Wake.scheduleFollowUp(app, System.currentTimeMillis() + 3 * 3_600_000L, lc.getString(R.string.cf_followup, what))
                said += lc.getString(R.string.cf_done_sym)
                "Symptom noted. A follow-up is scheduled in 3 hours."
            }
            TaskType.Intake -> {
                val kind = s["kind"]!!
                val amount = s["amount"]!!
                val key = when (kind) { "meal", "food" -> "meals"; "activity", "walk" -> "activities"; else -> kind }
                runCatching { sl.guardian.upsertDiary(LocalDate.now(), DiaryMerge.toSig(jo(key to amount))) }
                if (key == "meals") runCatching { mealEaten(amount) }
                val flag = Checks.intake(kind, amount, facts())
                if (flag != null) {
                    flags += flag
                    sl.graph.upsert(NodeType.Concern, flag.name.lowercase(), 2)
                }
                said += lc.getString(
                    when (flag) {
                        Flag.WaterLow -> R.string.cf_water_low
                        Flag.WaterHigh -> R.string.cf_water_high
                        Flag.SleepShort -> R.string.cf_sleep
                        Flag.PainUp -> R.string.cf_pain
                        Flag.MoodLow -> R.string.cf_mood
                        Flag.MealSkipped -> R.string.cf_meal
                        null -> R.string.cf_done_intake
                    }
                )
                if (flag == Flag.WaterLow) Wake.scheduleFollowUp(app, System.currentTimeMillis() + 90 * 60_000L, lc.getString(R.string.cf_water_low))
                "Saved $kind: $amount." + (flag?.let { " Flag: ${it.name}." } ?: "")
            }
        }
    }

    private suspend fun allergyClash(name: String): String? {
        val allergies = sl.repo.profileNow().allergies.split(',', ';').map { it.trim() }.filter { it.length >= 4 }
        val n = name.lowercase()
        return allergies.firstOrNull { a -> val x = a.lowercase(); n.contains(x) || x.contains(n) || (x.length >= 5 && n.contains(x.take(5))) }
    }

    private fun lines(items: List<com.simha.app.agenda.AgendaItem>) = kotlinx.serialization.json.buildJsonArray {
        items.forEach { add(kotlinx.serialization.json.JsonPrimitive(tasks.line(it))) }
    }

    private suspend fun picked(ref: String, onOne: suspend (com.simha.app.agenda.AgendaItem) -> String): String {
        val all = tasks.visible()
        if (all.isEmpty()) return buildJsonObject { put("error", "There are no reminders or alarms set.") }.toString()
        return when (val p = tasks.pick(ref)) {
            is Pick.One -> onOne(p.item)
            is Pick.Many -> buildJsonObject {
                put("candidates", lines(p.items))
                put("instruction", "Several reminders match. Ask the person which one, naming each briefly, then call again with its ref.")
            }.toString()
            Pick.None -> buildJsonObject {
                put("error", "No reminder matches that.")
                put("reminders", lines(all.take(10)))
                put("instruction", "Ask which one they mean, then call again with its ref.")
            }.toString()
        }
    }

    suspend fun listReminders(): String {
        val all = tasks.visible()
        return buildJsonObject {
            put("reminders", lines(all.take(10)))
            if (all.size > 10) put("more", all.size - 10)
            put("instruction", if (all.isEmpty()) "There are no reminders or alarms. Say so briefly." else "Tell the person the ones they asked about in plain words, not as a list. Never read the refs aloud.")
        }.toString()
    }

    suspend fun changeReminder(ref: String, what: String?, time: String?, repeat: String?): String {
        if (what.isNullOrBlank() && time.isNullOrBlank() && repeat.isNullOrBlank()) return err("Say what to change: what, time or repeat")
        val zNow = tasks.now()
        val rule = Repeat.parse(listOfNotNull(repeat, time).joinToString(" "), zNow)
        if (!repeat.isNullOrBlank() && rule == null) return err("Could not understand how often. Ask: once, today, tomorrow, every day, weekdays, or which days?")
        val r = picked(ref) { old ->
            if (old.rule.startsWith(Triggers.PREFIX) && (!time.isNullOrBlank() || !repeat.isNullOrBlank())) {
                return@picked err("This reminder goes off after an event, not at a clock time. To change it, cancel it and use remind_after with the new event or minutes.")
            }
            val day = rule?.second?.ifBlank { null } ?: if (rule == null && old.rule == com.simha.app.agenda.Rule.ONCE) old.date else ""
            val nt = time?.let { raw -> Clock.resolveAll(raw, Repeat.timeRef(day, zNow)).firstOrNull() ?: return@picked err("Could not understand the time. Ask the person for the new time again.") }
            val n = tasks.update(old, what, nt, rule) ?: return@picked err("That time has already passed. Ask for a later time.")
            com.simha.app.phone.Journal.push(com.simha.app.phone.Undoable("reminder_change") {
                sl.agenda.put(old)
                Wake.scheduleAll(app)
                true
            })
            Wake.scheduleAll(app)
            sl.repo.audit("reminder_changed", jo("ref" to TaskResolver.ref(n.id), "time" to n.time, "rule" to n.rule))
            buildJsonObject {
                put("status", "changed")
                put("reminder", tasks.line(n))
                put("instruction", "Confirm the change in one short sentence with the new time.")
            }.toString()
        }
        saveState()
        return r
    }

    suspend fun changeAfter(ref: String, after: String?, minutes: Int?): String {
        if (after.isNullOrBlank() && minutes == null) return err("Say the new event or the new minutes")
        val names = sl.guardian.medicines().first().filter { it.active }.map { it.name }
        val r = picked(ref) { old ->
            val p = Triggers.parse(old.rule) ?: return@picked err("This reminder is at a clock time, not after an event. Use change_reminder.")
            val rule = if (after.isNullOrBlank()) {
                val m = (minutes ?: p.minutes).coerceIn(0, 720)
                Triggers.PREFIX + p.type + ":" + p.key + ":" + (if (p.type == "noreply" && m == 0) 30 else m)
            } else {
                Triggers.rule(after, minutes ?: p.minutes, names) ?: return@picked err("Could not tell which event. Ask: after which medicine, which meal, or if no reply?")
            }
            val n = old.copy(rule = rule, active = true)
            sl.agenda.put(n)
            tasks.touch(n.id)
            com.simha.app.phone.Journal.push(com.simha.app.phone.Undoable("reminder_after_change") {
                sl.agenda.put(old)
                true
            })
            sl.repo.audit("reminder_after_changed", jo("rule" to rule))
            buildJsonObject {
                put("status", "changed")
                put("reminder", tasks.line(n))
                put("instruction", "Confirm in one short sentence, saying after what and how many minutes.")
            }.toString()
        }
        saveState()
        return r
    }

    suspend fun cancelReminder(ref: String, confirmed: Boolean): String {
        val r = picked(ref) { a ->
            if (!confirmed) {
                tasks.touch(a.id)
                return@picked buildJsonObject {
                    put("refused", "Not cancelled yet. Ask the person one yes or no question naming it, for example: shall I cancel the reminder to " + a.what.ifBlank { "wake up" } + " at " + a.time + "? Call again with confirmed true and ref " + TaskResolver.ref(a.id) + " only after a clear yes.")
                    put("reminder", tasks.line(a))
                }.toString()
            }
            tasks.cancel(a)
            com.simha.app.phone.Journal.push(com.simha.app.phone.Undoable("reminder_cancel") {
                tasks.restore(a)
                Wake.scheduleAll(app)
                true
            })
            Wake.scheduleAll(app)
            sl.repo.audit("reminder_cancelled", jo("ref" to TaskResolver.ref(a.id), "kind" to a.kind))
            buildJsonObject {
                put("status", "cancelled")
                put("reminder", tasks.line(a))
                put("instruction", "Confirm in one short sentence that it is cancelled and that they can say undo.")
            }.toString()
        }
        saveState()
        return r
    }

    suspend fun brief(now: LocalDateTime = LocalDateTime.now()): List<String> {
        val snap = sl.prefs.snap()
        val ms = System.currentTimeMillis()
        fun ago(t: Long): String {
            if (t <= 0) return "never"
            val m = (ms - t) / 60_000
            return when {
                m < 1 -> "just now"
                m < 60 -> "$m minutes ago"
                m < 1440 -> "${m / 60} h ${m % 60} min ago"
                else -> "${m / 1440} days ago"
            }
        }
        val out = mutableListOf<String>()
        out += "Now: " + now.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy, HH:mm", Locale.ENGLISH))
        out += "Last check-in answered fine: " + ago(snap.lastCheckinOk)
        out += "Phone last used: " + ago(snap.lastActivity)
        out += "Last talked with Simha: " + ago(CareStore.lastTalk(app))
        if (runCatching { Weather.isHeatDay(app) }.getOrDefault(false)) out += "Weather: heat day, risk of dehydration"
        if (flags.isNotEmpty()) out += "Watch today: " + flags.joinToString(", ") { it.name }
        if (forms.forms.isNotEmpty()) out += "Unfinished tasks: " + openFormLines().joinToString("; ")
        val up = runCatching { tasks.visible() }.getOrDefault(emptyList())
        if (up.isNotEmpty()) out += "Reminders and alarms set (" + up.size + "): " + up.take(8).joinToString("; ") { tasks.line(it) }
        runCatching {
            val zone = java.time.ZoneId.systemDefault()
            val since = LocalDate.now().minusDays(7).atStartOfDay(zone).toInstant().toEpochMilli()
            Routines.drift(sl.guardian.medicines().first(), sl.guardian.doses(since).first(), zone)
        }.getOrDefault(emptyList()).filter { Routines.hintDue(CareStore.hintAt(app, it.medicine), ms) }.take(1).forEach { d ->
            out += "Routine hint: " + d.medicine + " set for " + d.time + " is usually taken about " + kotlin.math.abs(d.lateMinutes) + " minutes " + (if (d.lateMinutes > 0) "later" else "earlier") + ". At a calm moment, offer once to move its reminder (update_medicine). Do not offer again if they say no."
            CareStore.markHint(app, d.medicine)
        }
        runCatching {
            val wake = com.simha.app.logic.Routine.learn(com.simha.app.wake.RoutineStore.load(app), ms, java.time.ZoneId.systemDefault()).wake
            if (wake != null) out += "Usually up and about from: " + "%02d:%02d".format(wake.hour, wake.minute)
        }
        runCatching {
            val meals = sl.agenda.active().mapNotNull { a -> Triggers.parse(a.rule)?.takeIf { it.type == "meal" }?.let { it.key to a.what } }
            if (meals.isNotEmpty()) {
                out += "After-meal reminders waiting: " + meals.joinToString("; ") { (k, w) -> w + " after " + (if (k == "any") "a meal" else k) } +
                    ". If that meal time has passed and they have not mentioned eating, ask once whether they have eaten. If yes, call log_diary with meals."
            }
        }
        tasks.recent.firstNotNullOfOrNull { id -> up.firstOrNull { it.id == id } }?.let { out += "Reminder last made or changed: ref " + TaskResolver.ref(it.id) + " (" + it.what.ifBlank { it.kind } + ")" }
        return out
    }
}

object Slots {
    private val cancel = listOf("cancel", "never mind", "nevermind", "forget it", "leave it", "stop that", "रहने दो", "छोड़ो", "रद्द", "వద్దు", "వదిలేయ్", "ಬೇಡ", "ಬಿಡಿ", "வேண்டாம்", "விடு")

    fun isCancel(t: String): Boolean {
        val l = t.lowercase().trim()
        return cancel.any { l == it || l.startsWith("$it ") || l.endsWith(" $it") || (l.length <= 24 && l.contains(it)) }
    }

    fun otherIntent(t: String, type: TaskType): Boolean {
        val mine = ToolIndex.toolsFor(type).toSet()
        val extra = ToolIndex.select(t, emptySet()) - ToolIndex.core.toSet() - mine
        return extra.isNotEmpty() || t.trim().endsWith("?")
    }

    private fun short(t: String, max: Int): String? {
        val c = t.trim().trimEnd('.', '!', '?', '।', ',').trim()
        if (c.isEmpty()) return null
        return c.takeIf { it.split(' ').count { w -> w.isNotBlank() } <= max }
    }

    fun value(slot: String, text: String, now: java.time.LocalTime): String? = when (slot) {
        "time" -> Clock.resolveAll(text, now).takeIf { it.isNotEmpty() }?.joinToString(",")
        "name" -> short(text, 5)
        "kind" -> null
        "amount" -> short(text, 8)
        else -> short(text, 12)
    }
}

object CareStore {
    private fun p(ctx: Context) = ctx.getSharedPreferences("care", Context.MODE_PRIVATE)
    fun lastTalk(ctx: Context): Long = p(ctx).getLong("last_talk", 0L)
    fun talked(ctx: Context) = p(ctx).edit().putLong("last_talk", System.currentTimeMillis()).apply()
    fun lastMaint(ctx: Context): Long = p(ctx).getLong("last_graph_maint", 0L)
    fun maintained(ctx: Context) = p(ctx).edit().putLong("last_graph_maint", System.currentTimeMillis()).apply()
    fun forms(ctx: Context): String? = p(ctx).getString("forms", null)
    fun saveForms(ctx: Context, json: String) = p(ctx).edit().putString("forms", json).apply()
    fun recent(ctx: Context): List<String> =
        if (System.currentTimeMillis() - p(ctx).getLong("recent_at", 0L) > 2 * 3_600_000L) emptyList()
        else p(ctx).getString("recent", "").orEmpty().split(",").filter { it.isNotBlank() }
    fun hintAt(ctx: Context, med: String): Long = p(ctx).getLong("hint_" + med.lowercase(), 0L)
    fun markHint(ctx: Context, med: String) = p(ctx).edit().putLong("hint_" + med.lowercase(), System.currentTimeMillis()).apply()
    fun saveRecent(ctx: Context, ids: List<String>) = p(ctx).edit().putString("recent", ids.joinToString(",")).putLong("recent_at", System.currentTimeMillis()).apply()
}
