package com.simha.app.llm

import com.simha.app.logic.FirstAid
import com.simha.app.logic.Guide
import com.simha.app.logic.MedicalProfile
import com.simha.app.logic.Situation
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

data class ContactInfo(val name: String, val phone: String, val role: String, val approved: Boolean, val id: String = "")

interface ToolHost {
    suspend fun getProfile(): JsonObject
    suspend fun getStatus(): JsonObject
    suspend fun logSymptom(text: String): String
    suspend fun markCheckinOk(): String
    suspend fun openEmergencyScreen(): String
    suspend fun dialEmergency(): String
    suspend fun allContacts(): List<ContactInfo>
    suspend fun callContact(c: ContactInfo): String
    suspend fun dialContact(c: ContactInfo): String
    suspend fun addContact(label: String, role: String, phone: String): String
    suspend fun setCallApproval(c: ContactInfo, allowed: Boolean): String
    suspend fun sendFamilyAlert(message: String): String
    suspend fun phoneAction(command: String): String = "{\"error\":\"not supported\"}"
    suspend fun findNearby(place: String): String = "{\"error\":\"not supported\"}"
    suspend fun changeSetting(setting: String, value: String): String = "{\"error\":\"not supported\"}"
    suspend fun recordingApproved(): Boolean
    suspend fun startRecording(): String
    suspend fun lookWithCamera(question: String): String
    suspend fun listReminders(): String = "{\"error\":\"not supported\"}"
    suspend fun changeReminder(ref: String, what: String?, time: String?, repeat: String?): String = "{\"error\":\"not supported\"}"
    suspend fun cancelReminder(ref: String, confirmed: Boolean): String = "{\"error\":\"not supported\"}"
    suspend fun updateMedicine(name: String, dose: String?, times: List<String>?): String = "{\"error\":\"not supported\"}"
    suspend fun removeMedicine(name: String, confirmed: Boolean): String = "{\"error\":\"not supported\"}"
    suspend fun findItems(kind: String, query: String?): String = "{\"error\":\"not supported\"}"
    suspend fun undoLast(): String = "{\"error\":\"not supported\"}"
    suspend fun endConversation(): String = "{\"error\":\"not supported\"}"
    suspend fun addAppointment(what: String, date: String, time: String, leadMinutes: Int, calendar: Boolean): String = "{\"error\":\"not supported\"}"
    suspend fun addNote(text: String): String = "{\"error\":\"not supported\"}"
    suspend fun deleteNote(ref: String, confirmed: Boolean): String = "{\"error\":\"not supported\"}"
    suspend fun remindAfter(what: String, after: String, minutes: Int): String = "{\"error\":\"not supported\"}"
    suspend fun changeAfter(ref: String, after: String?, minutes: Int?): String = "{\"error\":\"not supported\"}"
    suspend fun sendMessage(c: ContactInfo, text: String, app: String): String = "{\"error\":\"not supported\"}"
    suspend fun updateProfileField(field: String, value: String): String
    suspend fun rememberHealthDetail(kind: String, text: String): String
    suspend fun medicalProfile(): MedicalProfile
    suspend fun logDiary(update: JsonObject): String
    suspend fun remember(kind: String, text: String): String
    suspend fun takeMedicine(name: String, status: String): String
    suspend fun listMedicines(): JsonArray
    suspend fun playFamilyMessages(): String
    suspend fun addMedicine(name: String, dose: String, times: List<String>): String
    suspend fun noteTask(args: JsonObject): String = "{\"error\":\"not supported\"}"
    suspend fun audit(tool: String, args: String, result: String)
}

object SimhaTools {
    val profileFields = setOf("conditions", "medicines", "allergies", "doctor_name", "doctor_phone")

    val memoryKinds = setOf("fact", "person", "event")
    val doseStatuses = setOf("taken", "skipped")

    private fun tool(name: String, desc: String, props: Map<String, Pair<String, String>> = emptyMap(), required: Collection<String> = props.keys) = buildJsonObject {
        put("type", "function")
        putJsonObject("function") {
            put("name", name)
            put("description", desc)
            putJsonObject("parameters") {
                put("type", "object")
                putJsonObject("properties") {
                    props.forEach { (k, v) ->
                        putJsonObject(k) {
                            put("type", v.first)
                            if (v.first == "array") putJsonObject("items") { put("type", "string") }
                            put("description", v.second)
                        }
                    }
                }
                putJsonArray("required") { required.forEach { add(it) } }
            }
        }
    }

    val definitions: JsonArray = JsonArray(
        listOf(
            buildJsonObject {
                put("type", "function")
                putJsonObject("function") {
                    put("name", "note_task")
                    put("description", "Use this whenever the person mentions something new to do or a health amount: a medicine and its time, a new reminder, a symptom, or how much water, food, sleep, mood or pain. Call it once per item, even with only part of the details. The app asks any missing question itself and tells the person, so do not ask it yourself. To change or cancel a reminder that already exists, use change_reminder or cancel_reminder instead, never a new reminder.")
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            fun p(k: String, d: String) = putJsonObject(k) { put("type", "string"); put("description", d) }
                            p("type", "One of medicine, reminder, symptom, intake")
                            p("name", "Medicine name, only if said")
                            p("dose", "Medicine dose, only if said")
                            p("time", "Time in 24 hour HH:MM if you can tell, for example 17:00. Several times separated by commas. Otherwise exactly as the person said it")
                            p("what", "For a reminder: only the thing, 1 to 5 words, for example take almonds. No time, no remind me, no filler words. For a symptom: what they feel")
                            p("since", "For a symptom: since when")
                            p("severity", "For a symptom: how bad, in their words")
                            p("kind", "For intake: water, meal, sleep, mood or pain")
                            p("amount", "For intake: the amount in their words, for example 1 litre, 2 glasses, 4 hours, very sad")
                            p("repeat", "For a reminder: how often or which day, in English, for example every day, weekdays, every Monday, every 4 hours, tomorrow. Leave out for once today")
                        }
                        putJsonArray("required") { add("type") }
                    }
                }
            },
            tool("find_tool", "Search for another ability you need that is not in your tool list. Returns tools that become available on your next step.", mapOf("query" to ("string" to "What you want to do, in English"))),
            tool("get_profile", "Get the person's medical profile and name."),
            tool("list_contacts", "List all of the person's contacts right now with label, role and whether calls are approved."),
            tool("get_status", "Get last check-in time and recent activity."),
            tool("log_symptom", "Save a symptom the person describes, for the doctor and family.", mapOf("text" to ("string" to "What the person said"))),
            tool("mark_checkin_ok", "Record that the person said they are fine during a check-in."),
            tool("open_emergency_screen", "Open the step-by-step emergency screen."),
            tool("dial_emergency", "Open the phone dialer with 112. The person must press call."),
            tool("send_family_alert", "Send a text message to the family contacts right away (it is sent automatically when SMS permission is on).", mapOf("message" to ("string" to "Message text"))),
            tool("change_setting", "Change one of Simha's own settings when the person asks: language (en, hi, te, kn, ta), theme colour (dusk, ocean, lotus, sand), dark mode (on or off), vibration (on or off). After changing the language, reply in the new language.", mapOf("setting" to ("string" to "One of: language, theme, dark_mode, vibration"), "value" to ("string" to "For language: en, hi, te, kn or ta. For theme: dusk, ocean, lotus or sand. For dark_mode and vibration: on or off"))),
            tool("find_nearby", "Open Google Maps on the phone showing nearby places: hospitals, clinics, pharmacies or chemists, a kind of doctor (for example cardiologist), labs. Use it whenever the person asks for nearby care. Say that the map is open and they can tap a place to call or get directions.", mapOf("place" to ("string" to "What to search for, in English, for example: hospital, pharmacy, cardiologist, diagnostic lab"))),
            tool("phone_action", "Do something on the phone: set an alarm, turn do not disturb on or off, change volume or brightness, torch on or off, open an app, play music, open WhatsApp, read or cancel alarms. Every action can be undone.", mapOf("command" to ("string" to "The action as a short plain English command, for example: turn on do not disturb, set alarm for 6 am, volume up, undo"))),
            tool("start_recording", "Record a voice message. Only works if the person approved recording."),
            tool("look_with_camera", "Take a photo with the camera and describe it.", mapOf("question" to ("string" to "What to look for"))),
            tool("list_reminders", "List the person's reminders and alarms that are set, each with its ref, time and how often."),
            tool(
                "find_items",
                "Find anything Simha keeps for the person: reminders, alarms, appointments, medicines, notes or contacts. Returns each with its ref.",
                mapOf(
                    "kind" to ("string" to "One of all, reminder, appointment, medicine, note, contact"),
                    "query" to ("string" to "Words to look for, or empty for everything of that kind"),
                ),
                required = listOf("kind"),
            ),
            tool("undo_last", "Undo the last thing Simha changed: a reminder, appointment, medicine change, note or alarm. Use it when the person says undo, go back, or that was wrong."),
            tool("end_conversation", "The person is done talking for now: they said goodbye, goodnight, see you, thanks that is all, I will sleep now, or anything that closes the talk, in any language. Say one short warm goodbye in your reply. Simha then stops listening until they start again. Do not ask anything more."),
            tool(
                "add_appointment",
                "Save a doctor visit, test or other appointment with a reminder before it. Optionally also open the phone calendar to add it there.",
                mapOf(
                    "what" to ("string" to "What and where, for example eye check-up at Apollo"),
                    "date" to ("string" to "Date as YYYY-MM-DD, or words: today, tomorrow, Monday"),
                    "time" to ("string" to "Time in 24 hour HH:MM, or as the person said it"),
                    "remind_before_minutes" to ("integer" to "Minutes before to remind, default 60"),
                    "add_to_calendar" to ("boolean" to "true if the person wants it in their phone calendar too"),
                ),
                required = listOf("what", "date", "time"),
            ),
            tool("add_note", "Save a short note the person wants kept, for example where they kept the spare key, or what the doctor said.", mapOf("text" to ("string" to "The note in a few words"))),
            tool(
                "delete_note",
                "Delete a saved note. Ask a yes or no question naming it first, then call with confirmed true after a clear yes.",
                mapOf("ref" to ("string" to "The note ref or words from it"), "confirmed" to ("boolean" to "true only after a clear yes")),
                required = listOf("ref"),
            ),
            tool(
                "remind_after",
                "Remind the person after something happens instead of at a clock time: after taking a medicine, after breakfast, lunch, dinner or a meal, or again if they do not reply to a reminder. It repeats each time until cancelled.",
                mapOf(
                    "what" to ("string" to "What to remind, for example check sugar"),
                    "after" to ("string" to "The event in English: taking Metformin, breakfast, lunch, dinner, a meal, no reply"),
                    "minutes" to ("integer" to "Minutes after the event, 0 to 720"),
                ),
                required = listOf("what", "after"),
            ),
            tool(
                "change_after",
                "Change a reminder that goes off after an event: the event (a medicine, breakfast, lunch, dinner, a meal, or no reply) or the minutes after it.",
                mapOf(
                    "ref" to ("string" to "The ref, or the person's words for it"),
                    "after" to ("string" to "New event in English, only if it changes: taking Metformin, lunch, a meal, no reply"),
                    "minutes" to ("integer" to "New minutes after the event, only if it changes, 0 to 720"),
                ),
                required = listOf("ref"),
            ),
            tool(
                "send_message",
                "Open WhatsApp or SMS with a message ready to a contact. The person presses send.",
                mapOf(
                    "who" to ("string" to "Label, name or role"),
                    "text" to ("string" to "The message, in the person's language"),
                    "app" to ("string" to "whatsapp or sms"),
                ),
                required = listOf("who", "text"),
            ),
            tool(
                "change_reminder",
                "Change a reminder or alarm that already exists: its time, its text or how often it repeats. Use the ref from the situation or list_reminders, or the person's words for it.",
                mapOf(
                    "ref" to ("string" to "The ref, for example 3fa8c1, or the person's words: it, the 5 pm one, sugar tablet"),
                    "time" to ("string" to "New time in 24 hour HH:MM, or as the person said it"),
                    "what" to ("string" to "New text of the reminder"),
                    "repeat" to ("string" to "New repeat or day in English: once, today, tomorrow, every day, weekdays, every Monday, every 4 hours"),
                ),
                required = listOf("ref"),
            ),
            tool(
                "cancel_reminder",
                "Cancel a reminder or alarm that already exists. First call without confirmed to get the exact one, ask the person a yes or no question naming it, then call again with confirmed true after a clear yes.",
                mapOf(
                    "ref" to ("string" to "The ref, or the person's words for it"),
                    "confirmed" to ("boolean" to "true only after the person clearly said yes to cancelling this exact reminder"),
                ),
                required = listOf("ref"),
            ),
            tool(
                "update_medicine",
                "Change an existing medicine: replace its times or its dose. The new times replace the old ones.",
                mapOf(
                    "name" to ("string" to "Medicine name"),
                    "dose" to ("string" to "New dose, only if it changes"),
                    "times" to ("array" to "All new times of day in 24 hour HH:MM, only if they change"),
                ),
                required = listOf("name"),
            ),
            tool(
                "remove_medicine",
                "Stop a medicine and its reminders when the person says they no longer take it. Ask a yes or no question naming it first, then call with confirmed true after a clear yes.",
                mapOf(
                    "name" to ("string" to "Medicine name"),
                    "confirmed" to ("boolean" to "true only after the person clearly said yes"),
                ),
                required = listOf("name"),
            ),
            tool(
                "remember_health_detail",
                "Save a health detail the person mentions: a condition, a medicine or an allergy. Duplicates are ignored.",
                mapOf("kind" to ("string" to "One of condition, medicine, allergy"), "text" to ("string" to "The detail, in a few words")),
            ),
            tool(
                "update_profile_field",
                "Add a note to a profile field. Existing text is kept.",
                mapOf("field" to ("string" to "One of conditions, medicines, allergies, doctor_name, doctor_phone"), "value" to ("string" to "Text to add")),
            ),
            tool(
                "get_first_aid",
                "Get the fixed step-by-step first-aid guide for a health situation. Use it whenever the person describes a fall, pain, dizziness, breathlessness, bleeding, a burn, fever, sugar problems, an allergic reaction or a medicine mistake. Never answer such situations without it.",
                mapOf("situation" to ("string" to "Short description in English of only the signs that are present. Start with one of: ${Situation.entries.joinToString(", ") { it.key }}")),
            ),
            tool(
                "log_diary",
                "Save what the person tells you about their day into today's diary. Only send what they said. Earlier entries of the day are kept.",
                mapOf(
                    "meals" to ("string" to "Meals eaten, comma separated"),
                    "water" to ("string" to "How much water, for example 4 glasses"),
                    "mood" to ("string" to "Mood in a few words"),
                    "pain" to ("string" to "Any pain and where"),
                    "sleep" to ("string" to "How they slept"),
                    "activities" to ("string" to "What they did, comma separated"),
                    "visitors" to ("string" to "Who visited or called, comma separated"),
                    "notes" to ("string" to "Anything else worth remembering"),
                ),
                required = emptyList(),
            ),
            tool(
                "remember",
                "Remember something about the person's life for later conversations.",
                mapOf("kind" to ("string" to "One of fact, person, event"), "text" to ("string" to "What to remember, in one short sentence, for example: Priya is the daughter who lives in Pune")),
            ),
            tool(
                "take_medicine",
                "Record that the person took or skipped a medicine.",
                mapOf("name" to ("string" to "Medicine name"), "status" to ("string" to "taken or skipped")),
            ),
            tool("list_medicines", "List the person's medicines with times and today's dose status."),
            tool(
                "scam_check",
                "Check a suspicious call, message or request for scam signs. Use it whenever the person mentions a stranger asking for money, OTP, PIN, KYC, a link or an app.",
                mapOf("description" to ("string" to "What happened, in English")),
            ),
            tool(
                "call_contact",
                "Call any contact. Match by label, name or role (family, neighbour, doctor, hospital) in any language. Only calls contacts the person approved. If several match, candidates are returned: ask which one.",
                mapOf("who" to ("string" to "What the person said, for example my neighbour, Ravi, the doctor")),
            ),
            tool("dial_contact", "Open the phone dialer with a contact's number. The person presses call. Works for any contact.", mapOf("who" to ("string" to "Label, name or role"))),
            tool(
                "add_contact",
                "Save a new contact. Only after reading the number back and the person clearly said yes.",
                mapOf(
                    "label" to ("string" to "Name or label, for example Ravi"),
                    "role" to ("string" to "One of family, neighbour, doctor"),
                    "phone" to ("string" to "10 digit Indian mobile number"),
                    "confirmed" to ("boolean" to "true only if the person said yes after you read the number back"),
                ),
            ),
            tool(
                "set_call_approval",
                "Allow or stop automatic calls to one contact. Only after the person explicitly said yes to a direct question.",
                mapOf(
                    "who" to ("string" to "Label, name or role"),
                    "allowed" to ("boolean" to "true to allow calls, false to stop"),
                    "confirmed" to ("boolean" to "true only if the person explicitly said yes"),
                ),
            ),
            tool("play_family_messages", "Play the person's unplayed voice messages from their family."),
            tool(
                "add_medicine",
                "Save a medicine the person takes, with reminders. Use it only after you know the name, the dose and the times of day. Saving a medicine with the same name updates it.",
                mapOf(
                    "name" to ("string" to "Medicine name"),
                    "dose" to ("string" to "Dose, for example 500mg or 1 tablet. Empty if unknown"),
                    "times" to ("array" to "Times of day in 24 hour HH:MM, for example 08:00 and 20:00"),
                ),
                required = listOf("name", "times"),
            ),
        )
    )

    private val byName: Map<String, JsonObject> by lazy { definitions.associateBy { it.jsonObject["function"]!!.jsonObject["name"]!!.jsonPrimitive.content }.mapValues { it.value.jsonObject } }

    val allNames: Set<String> by lazy { byName.keys }

    fun definitionsFor(names: Collection<String>): JsonArray = JsonArray(names.distinct().mapNotNull { byName[it] })

    private fun err(m: String) = buildJsonObject { put("error", m) }.toString()
    private fun refuse(m: String) = buildJsonObject { put("refused", m) }.toString()
    private fun ok(m: String) = buildJsonObject { put("result", m) }.toString()

    fun parseTimes(raw: List<String>): List<String> = raw.mapNotNull { t ->
        val m = Regex("^\\s*(\\d{1,2})[:.](\\d{2})\\s*$").matchEntire(t) ?: return@mapNotNull null
        val h = m.groupValues[1].toInt()
        val mi = m.groupValues[2].toInt()
        if (h in 0..23 && mi in 0..59) "%02d:%02d".format(h, mi) else null
    }.distinct().sorted()

    private fun JsonObject.flag(k: String): Boolean? = this[k]?.jsonPrimitive?.contentOrNull?.trim()?.lowercase()?.let { if (it == "true") true else if (it == "false") false else null }

    fun contactsJson(all: List<ContactInfo>): JsonArray = buildJsonArray {
        all.forEach { add(buildJsonObject { put("label", it.name); put("role", it.role); put("approved_to_call", it.approved) }) }
    }

    private suspend inline fun pick(who: String, host: ToolHost, fail: (String) -> Nothing): ContactInfo {
        val all = host.allContacts()
        val m = ContactMatch.find(who, all)
        if (m.isEmpty()) fail(buildJsonObject { put("error", "No contact matches that"); put("contacts", contactsJson(all)) }.toString())
        if (m.size > 1) fail(buildJsonObject { put("candidates", contactsJson(m)); put("instruction", "Several contacts match. Ask the person which one.") }.toString())
        return m[0]
    }

    private fun JsonObject.str(k: String): String? = this[k]?.jsonPrimitive?.contentOrNull?.trim()?.ifEmpty { null }

    suspend fun dispatch(name: String, argsJson: String, host: ToolHost): String {
        val args = try {
            Json.parseToJsonElement(argsJson.ifBlank { "{}" }).jsonObject
        } catch (e: Exception) {
            val r = err("Arguments were not valid JSON")
            host.audit(name, argsJson, r)
            return r
        }
        val result = try {
            execute(name, args, host)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            err(e.message ?: "Tool failed")
        }
        host.audit(name, argsJson, result)
        return result
    }

    private suspend fun execute(name: String, a: JsonObject, host: ToolHost): String {
        when (name) {
            "note_task" -> return host.noteTask(a)
            "find_tool" -> {
                val names = com.simha.app.care.ToolIndex.search(a.str("query") ?: return err("query is required"))
                return buildJsonObject { putJsonArray("loaded") { names.forEach { add(it) } }; put("result", if (names.isEmpty()) "No matching ability." else "These tools are now available.") }.toString()
            }
            "get_profile" -> return host.getProfile().toString()
            "list_contacts" -> return contactsJson(host.allContacts()).toString()
            "get_status" -> return host.getStatus().toString()
            "log_symptom" -> {
                val t = a.str("text") ?: return err("text is required")
                return ok(host.logSymptom(t))
            }
            "mark_checkin_ok" -> return ok(host.markCheckinOk())
            "open_emergency_screen" -> return ok(host.openEmergencyScreen())
            "dial_emergency" -> return ok(host.dialEmergency())
            "call_contact" -> {
                val c = pick(a.str("who") ?: return err("who is required"), host) { return it }
                if (!c.approved) return refuse("This contact is not approved for calls. Tell the person kindly, and offer to open the dialer with dial_contact so they press call, or to prepare a text with send_family_alert. Offer to allow calls only by asking a direct yes or no question.")
                return ok(host.callContact(c))
            }
            "dial_contact" -> {
                val c = pick(a.str("who") ?: return err("who is required"), host) { return it }
                return ok(host.dialContact(c))
            }
            "add_contact" -> {
                val label = a.str("label")?.take(60) ?: return err("label is required")
                val role = when (a.str("role")?.lowercase()) {
                    "family" -> "family"
                    "neighbour", "neighbor" -> "neighbor"
                    "doctor" -> "doctor"
                    else -> return err("role must be family, neighbour or doctor")
                }
                val phone = ContactMatch.normalizeIndian(a.str("phone") ?: return err("phone is required")) ?: return err("That is not a valid 10 digit Indian mobile number. Ask the person to say it again.")
                if (a.flag("confirmed") != true) return refuse("Read the number back to the person and get a clear yes first, then call again with confirmed true.")
                return ok(host.addContact(label, role, phone))
            }
            "set_call_approval" -> {
                val allowed = a.flag("allowed") ?: return err("allowed is required")
                val c = pick(a.str("who") ?: return err("who is required"), host) { return it }
                if (a.flag("confirmed") != true) return refuse("Ask the person a direct yes or no question first, then call again with confirmed true only after they say yes.")
                return ok(host.setCallApproval(c, allowed))
            }
            "change_setting" -> {
                val k = a.str("setting") ?: return err("setting is required")
                val v = a.str("value") ?: return err("value is required")
                return ok(host.changeSetting(k, v))
            }
            "find_nearby" -> {
                val p = a.str("place") ?: "hospital"
                return ok(host.findNearby(p))
            }
            "phone_action" -> {
                val c = a.str("command") ?: return err("command is required")
                return ok(host.phoneAction(c))
            }
            "send_family_alert" -> {
                val m = a.str("message") ?: return err("message is required")
                return ok(host.sendFamilyAlert(m))
            }
            "start_recording" -> {
                if (!host.recordingApproved()) return refuse("Recording is not approved. The person can approve it in Settings.")
                return ok(host.startRecording())
            }
            "look_with_camera" -> return ok(host.lookWithCamera(a.str("question") ?: "Describe what you see."))
            "list_reminders" -> return host.listReminders()
            "find_items" -> {
                val k = a.str("kind")?.lowercase() ?: "all"
                if (k !in setOf("all", "reminder", "alarm", "appointment", "medicine", "note", "contact")) return err("kind must be all, reminder, appointment, medicine, note or contact")
                return host.findItems(k, a.str("query")?.take(80))
            }
            "undo_last" -> return host.undoLast()
            "end_conversation" -> return host.endConversation()
            "add_appointment" -> {
                val w = a.str("what")?.take(120) ?: return err("what is required")
                val d = a.str("date")?.take(40) ?: return err("date is required")
                val t = a.str("time")?.take(40) ?: return err("time is required")
                val lead = a["remind_before_minutes"]?.jsonPrimitive?.intOrNull ?: 60
                return host.addAppointment(w, d, t, lead.coerceIn(0, 2880), a.flag("add_to_calendar") == true)
            }
            "add_note" -> return host.addNote(a.str("text")?.take(300) ?: return err("text is required"))
            "delete_note" -> return host.deleteNote(a.str("ref")?.take(80) ?: return err("ref is required"), a.flag("confirmed") == true)
            "remind_after" -> {
                val w = a.str("what")?.take(120) ?: return err("what is required")
                val e = a.str("after")?.take(80) ?: return err("after is required")
                val m = a["minutes"]?.jsonPrimitive?.intOrNull ?: 0
                if (m !in 0..720) return err("minutes must be 0 to 720")
                return host.remindAfter(w, e, m)
            }
            "change_after" -> {
                val r = a.str("ref") ?: return err("ref is required")
                val e = a.str("after")?.take(80)
                val m = a["minutes"]?.jsonPrimitive?.intOrNull
                if (e == null && m == null) return err("Give a new event or new minutes")
                if (m != null && m !in 0..720) return err("minutes must be 0 to 720")
                return host.changeAfter(r.take(80), e, m)
            }
            "send_message" -> {
                val t = a.str("text")?.take(500) ?: return err("text is required")
                val app = if (a.str("app")?.lowercase() == "sms") "sms" else "whatsapp"
                val c = pick(a.str("who") ?: return err("who is required"), host) { return it }
                return host.sendMessage(c, t, app)
            }
            "change_reminder" -> {
                val r = a.str("ref") ?: return err("ref is required")
                val what = a.str("what")?.take(120)
                val time = a.str("time")?.take(60)
                val rep = a.str("repeat")?.take(60)
                if (what == null && time == null && rep == null) return err("Give a new time, text or repeat")
                return host.changeReminder(r.take(80), what, time, rep)
            }
            "cancel_reminder" -> {
                val r = a.str("ref") ?: return err("ref is required")
                return host.cancelReminder(r.take(80), a.flag("confirmed") == true)
            }
            "update_medicine" -> {
                val n = a.str("name") ?: return err("name is required")
                val dose = a.str("dose")?.take(60)
                val times = when (val t = a["times"]) {
                    is JsonArray -> parseTimes(t.map { it.jsonPrimitive.content })
                    null -> null
                    else -> parseTimes(t.jsonPrimitive.content.split(","))
                }
                if (times != null && times.isEmpty()) return err("times must be like 08:00")
                if (dose == null && times == null) return err("Give a new dose or new times")
                return host.updateMedicine(n.take(80), dose, times?.take(8))
            }
            "remove_medicine" -> {
                val n = a.str("name") ?: return err("name is required")
                return host.removeMedicine(n.take(80), a.flag("confirmed") == true)
            }
            "remember_health_detail" -> {
                val k = a.str("kind")?.lowercase() ?: return err("kind is required")
                if (k !in HealthMemory.kinds) return err("kind must be condition, medicine or allergy")
                val t = a.str("text") ?: return err("text is required")
                return ok(host.rememberHealthDetail(k, t.take(200)))
            }
            "update_profile_field" -> {
                val f = a.str("field") ?: return err("field is required")
                if (f !in profileFields) return err("Unknown field")
                val v = a.str("value") ?: return err("value is required")
                return ok(host.updateProfileField(f, v))
            }
            "get_first_aid" -> {
                val t = a.str("situation") ?: return err("situation is required")
                val sit = FirstAid.match(t) ?: return err("Unknown situation. Use one of: " + Situation.entries.joinToString(", ") { it.key })
                val g = FirstAid.guide(sit, host.medicalProfile())
                val urgent = FirstAid.dangerous(sit, t)
                val note = if (urgent) {
                    host.openEmergencyScreen()
                    "Danger signs are present. The emergency screen has been opened. Tell the person calmly to call 112 now, then keep guiding them through the steps while help comes."
                } else {
                    "No danger sign has been mentioned yet. Guide them step by step, ask about each danger sign one at a time, and if any is present call get_first_aid again describing it."
                }
                return guideJson(g, urgent, note)
            }
            "log_diary" -> {
                val u = DiaryMerge.update(DiaryMerge.allKeys.associateWith { a.str(it) })
                if (u.isEmpty()) return err("Nothing to save")
                return ok(host.logDiary(u))
            }
            "remember" -> {
                val k = a.str("kind")?.lowercase() ?: return err("kind is required")
                if (k !in memoryKinds) return err("kind must be fact, person or event")
                val t = a.str("text") ?: return err("text is required")
                return ok(host.remember(k, t.take(300)))
            }
            "take_medicine" -> {
                val n = a.str("name") ?: return err("name is required")
                val s = a.str("status")?.lowercase() ?: return err("status is required")
                if (s !in doseStatuses) return err("status must be taken or skipped")
                return ok(host.takeMedicine(n, s))
            }
            "list_medicines" -> return host.listMedicines().toString()
            "scam_check" -> {
                val d = a.str("description") ?: return err("description is required")
                return scamJson(Scam.check(d))
            }
            "play_family_messages" -> return ok(host.playFamilyMessages())
            "add_medicine" -> {
                val n = a.str("name") ?: return err("name is required")
                val raw = when (val t = a["times"]) {
                    is JsonArray -> t.map { it.jsonPrimitive.content }
                    null -> emptyList()
                    else -> t.jsonPrimitive.content.split(",")
                }
                val times = parseTimes(raw)
                if (times.isEmpty()) return err("times must be like 08:00")
                return ok(host.addMedicine(n.take(80), (a.str("dose") ?: "").take(60), times.take(8)))
            }
            else -> return err("Unknown tool")
        }
    }

    fun guideJson(g: Guide, urgent: Boolean, note: String): String = buildJsonObject {
        put("situation", g.situation.key)
        put("title", g.situation.title)
        put("call_112_now", urgent)
        put("instruction", note)
        putJsonArray("steps") { g.steps.forEach { add(it) } }
        putJsonArray("danger_signs_that_mean_call_112") { g.danger.forEach { add(it) } }
        putJsonArray("personal_notes") { g.personal.forEach { add(it) } }
    }.toString()

    fun scamJson(r: ScamReport): String = buildJsonObject {
        put("risk", if (r.high) "high" else "unclear")
        putJsonArray("warning_signs") { r.signals.forEach { add(it) } }
        putJsonArray("rules") { r.rules.forEach { add(it) } }
        put(
            "instruction",
            if (r.high) "This looks like a scam. Calmly tell the person to hang up, share nothing and pay nothing, and offer to call their family."
            else "Not clearly a scam, but tell the person the rules in simple words and to check with family before acting.",
        )
    }.toString()
}
