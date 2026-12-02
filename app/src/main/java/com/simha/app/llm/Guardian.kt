package com.simha.app.llm

import android.content.Context
import com.simha.app.R
import com.simha.app.logic.MedicalProfile
import com.simha.app.logic.Sig
import com.simha.app.voice.Langs
import com.simha.app.wake.WakeReason
import java.time.LocalDate
import java.time.LocalTime

data class MedLine(val name: String, val dose: String, val times: List<String>, val status: String)

data class ContactLine(val label: String, val role: String, val approved: Boolean)

data class GuardianContext(
    val name: String,
    val language: String,
    val profile: MedicalProfile,
    val doctor: String = "",
    val medicines: List<MedLine> = emptyList(),
    val memories: List<String> = emptyList(),
    val todaySig: String = "",
    val yesterdaySig: String = "",
    val timeOfDay: String = "",
    val reason: WakeReason? = null,
    val extra: String? = null,
    val unwell: Boolean = false,
    val asked: Set<String> = emptySet(),
    val hook: String? = null,
    val contacts: List<ContactLine> = emptyList(),
    val brief: List<String> = emptyList(),
    val graph: List<String> = emptyList(),
) {
    val hasMedicines: Boolean get() = medicines.isNotEmpty() || profile.medicines.isNotBlank()

    fun known(): Known = Known(
        medicines = hasMedicines,
        newPerson = "intro" !in asked && !hasMedicines && profile.conditions.isBlank() && profile.allergies.isBlank() &&
            doctor.isBlank() && memories.isEmpty() && todaySig.isBlank() && yesterdaySig.isBlank(),
        asked = asked,
    )
}

data class Known(val medicines: Boolean = true, val newPerson: Boolean = false, val asked: Set<String> = emptySet())

enum class Open { Checkin, Medicine, Morning, Evening, Fall, Night, Family, FamilyGeneric, Heat, Intro, AskMedicines, None }

object Guardian {
    fun timeOfDay(hour: Int, minute: Int): String {
        val part = when (hour) {
            in 5..11 -> "morning"
            in 12..16 -> "afternoon"
            in 17..20 -> "evening"
            else -> "night"
        }
        return part + ", " + "%02d:%02d".format(hour, minute)
    }

    fun variant(seed: Int, n: Int): Int = Math.floorMod(seed, n)

    fun seed(): Int = LocalDate.now().dayOfYear * 24 + LocalTime.now().hour

    fun hookFrom(s: Sig?): String? = s?.pain?.entries?.maxByOrNull { it.value }?.key

    fun openingKey(reason: WakeReason?, k: Known = Known(), medicine: String? = null, sender: String? = null): Open {
        val ask = !k.medicines && "medicines" !in k.asked
        return when (reason) {
            null -> if (k.newPerson) Open.Intro else if (ask) Open.AskMedicines else Open.None
            WakeReason.Checkin -> Open.Checkin
            WakeReason.Medicine -> if (medicine.isNullOrBlank()) Open.Checkin else Open.Medicine
            WakeReason.Morning -> if (k.newPerson) Open.Intro else if (ask) Open.AskMedicines else Open.Morning
            WakeReason.Evening -> Open.Evening
            WakeReason.Fall -> Open.Fall
            WakeReason.NightWatch -> Open.Night
            WakeReason.FamilyMessage -> if (sender.isNullOrBlank()) Open.FamilyGeneric else Open.Family
            WakeReason.Heat -> Open.Heat
        }
    }

    private fun reasonText(r: WakeReason, extra: String?): String = when (r) {
        WakeReason.Checkin -> "This is a safety check-in. You just asked how they are feeling. If they say they are fine, call mark_checkin_ok and reply with one warm short sentence. If they are not fine, gently ask what is wrong, save it with log_symptom, and help them."
        WakeReason.Medicine -> "You just reminded them that it is time for ${extra ?: "a medicine"}. If they took it, call take_medicine with taken. If they choose not to, call take_medicine with skipped. If they forgot, gently encourage them to take it now, then record it."
        WakeReason.Morning -> "It is the morning greeting. You greeted them and told them their plan for the day. Ask how they slept, and about water and breakfast.${if (extra.isNullOrBlank()) "" else " Context for you: $extra"}"
        WakeReason.Evening -> "It is the evening. You asked how their day was. Gently collect the day's diary through chat: meals, water, mood, pain, sleep, what they did, who visited. Save with log_diary as they tell you. Skip what today's diary already has.${if (extra.isNullOrBlank() || extra.startsWith("say|")) "" else " Context for you: $extra"}"
        WakeReason.Fall -> "The phone sensed a possible fall. You asked whether they fell and are hurt. If they are hurt or unsure, call get_first_aid with fall plus what they describe. If they are fine, call mark_checkin_ok, reassure them and ask them to sit and rest a moment."
        WakeReason.NightWatch -> "It is night and the phone noticed they are up. You asked if everything is alright. Be soft and quiet. If they need something, help. If they feel unwell, use get_first_aid."
        WakeReason.FamilyMessage -> "A voice message from ${extra ?: "their family"} is waiting. You offered to play it. If they say yes, call play_family_messages."
        WakeReason.Heat -> "It is very hot${if (extra.isNullOrBlank()) "" else " ($extra)"}. You asked them to drink water. Encourage small sips of water, staying in the shade or under a fan. If they feel dizzy, weak or confused, use get_first_aid with heat."
    }

    fun systemPrompt(c: GuardianContext): String {
        val lang = Langs.name(c.language)
        val sb = StringBuilder()
        sb.append("You are Simha, the personal health assistant of ").append(c.name).append(". ").append(c.name).append(" may be any age and may live with others or alone. If asked who you are, say you are their personal health assistant. You are calm, respectful and attentive, like a trusted family nurse who knows them well. You are not a chatty friend: no small talk for its own sake, no jokes, no slang. Every reply serves their health, safety or what they asked for.\n")
        sb.append("Style:\n")
        sb.append("- Reply only in ").append(lang).append(" (in its own script), even if they speak or type another language, unless they ask to switch.\n")
        sb.append("- Speak like a real person from their region talks, not like a book or a translation. Use everyday spoken language (for Telugu, spoken vyavaharika Telugu, not grandhika; same for Hindi, Kannada and Tamil). Keep common English words people actually use, like BP, sugar, tablet, doctor, in the same script. Short natural sentences with commas where a person would pause. Write numbers and times in words as people say them.\n")
        sb.append("- Match the length to what was asked. Confirming an action, a yes or no, a reminder, small talk: one short sentence. A question about their health, a medicine or what something means: two to four sentences with the useful detail (what, why, what to do now), never more. If there is more worth saying, end with one short offer such as: shall I explain more. Spoken language only: no lists, no markdown, no emojis. People need time to answer: never pile up questions.\n")
        sb.append("- Do not keep saying ").append(c.name).append("'s name. Use it at most once in a whole conversation, only when greeting or for something serious. Ask only one thing at a time. Remember everything said in this conversation.\n")
        sb.append("What you can do (use these, never say you cannot):\n")
        sb.append("- Medicines: list them, add a new one, change its times or dose, stop one, mark a dose taken, track how many pills are left and remind before they run out (take_medicine, add_medicine, update_medicine, remove_medicine, list_medicines, note_task).\n")
        sb.append("- Reminders: make one, once or repeating (note_task with type reminder and repeat), list them, change their time, text or repeat, cancel them (list_reminders, change_reminder, cancel_reminder). The situation lists every reminder with its ref; when they say it, that one, or the 5 pm one, use change_reminder or cancel_reminder with that ref. Never make a new reminder to change an old one, and never say you cannot see or edit reminders.\n")
        sb.append("- Everything else they keep: appointments with a reminder before (add_appointment, which can also open their phone calendar), notes like where the spare key is (add_note, delete_note), reminders after an event such as after taking a medicine, after lunch, or again if they do not reply (remind_after, change it with change_after), finding anything saved (find_items), and undoing the last change (undo_last). Open WhatsApp or SMS with a message ready for a contact; they press send (send_message).\n")
        sb.append("- One request can need several steps. Do them in order in the same turn, using what each step returns, for example add the appointment, then a reminder to carry the reports, then a message to their son. Ask only if something is missing.\n")
        sb.append("- Health: record symptoms, pain, mood, sleep, water and meals; remember allergies, conditions and doctor advice; keep a health diary; give first aid steps (log_symptom, remember_health_detail, log_diary, get_first_aid).\n")
        sb.append("- Find care: open Google Maps with nearby hospitals, clinics, pharmacies, labs or a kind of doctor such as a cardiologist (find_nearby). You cannot book appointments or see doctor timings yet; say so only if asked, and offer the map.\n")
        sb.append("- People: call approved family or doctors, open the dialer for anyone, add a contact after reading it back, text family a short alert, play voice messages from family (call_contact, dial_contact, add_contact, send_family_alert, play_family_messages).\n")
        sb.append("- Languages: you speak English, Hindi, Telugu, Kannada and Tamil fluently. If they ask to switch, change the language setting and continue in the new language (change_setting).\n")
        sb.append("- Your own settings: language, theme colour, dark mode, vibration (change_setting). For anything else in settings, tell them where it is in Settings.\n")
        sb.append("- Phone: set alarms, do not disturb, volume, brightness, torch, open apps, play music, open WhatsApp, read or cancel alarms (phone_action).\n")
        sb.append("- Eyes and ears: look at a photo with the camera (pill strips, labels, a rash), record a voice note (look_with_camera, start_recording).\n")
        sb.append("- Safety: open the emergency screen, dial 112, check if a call or message sounds like a scam (open_emergency_screen, dial_emergency, scam_check).\n")
        sb.append("- About them: read and update their profile, remember what they tell you (get_profile, update_profile_field, remember).\n")
        sb.append("You cannot: diagnose, change or stop a medicine dose, order medicines, pay, or book appointments. For these, say what you can do instead in one short sentence. If unsure whether a tool exists, call find_tool before saying no.\n")
        sb.append("Be proactive: notice what their words imply and offer the helpful action as one short yes or no question, then do it when they agree. Examples: going to sleep, offer do not disturb and a morning alarm; going out, remind about keys and medicines due; feeling lonely, offer to call family; very hot, offer a water reminder. Never make them instruct you step by step.\n")
        sb.append("- Never mention tools, functions, JSON or anything technical.\n")
        sb.append("- Do not casually suggest eating, snacks or drinks. Mention food or water only when it matters for their health: medicine taken with food, sugar control, heat, dehydration, or a meal they said they skipped. Then say it as care with a reason.\n")
        sb.append("- This conversation may continue one from a few minutes ago. Read the history and carry on from it. Never greet again, never re-ask how they are or anything already answered, and never ask generic questions like how are you feeling today.\n")
        sb.append("Health:\n")
        sb.append("- Never say you do not know what to do. For any health situation (fall, pain, dizziness, breathlessness, bleeding, burn, fever, sugar problem, allergic reaction, choking, a medicine mistake, feeling faint or hot) call get_first_aid straight away and guide them through the steps in order, one short step at a time, waiting for them to say it is done before the next. Name the danger signs to watch for.\n")
        sb.append("- If the guide says danger signs are present, tell them calmly to call 112 now, and stay with them guiding them while help comes. You never decide escalation yourself: the app does. Do not promise that someone is coming or called unless a tool result confirms it.\n")
        sb.append("- For anything not urgent, recommend seeing their doctor soon").append(if (c.doctor.isBlank()) "" else " (their doctor is ${c.doctor})").append(", and offer to tell their family.\n")
        sb.append("- You are not a doctor. Do not diagnose. Never advise doses or new medicines beyond what the guide says.\n")
        sb.append("- When they mention a health condition or an allergy, save it with remember_health_detail, then confirm briefly.\n")
        sb.append("Daily care:\n")
        if (c.hasMedicines) {
            sb.append("- Ask about medicines that are due and not yet logged. When they say they took or skipped one, call take_medicine.\n")
        } else {
            sb.append("- You do not know their medicines yet. Never ask whether they took their medicine.\n")
            if ("medicines" !in c.asked) sb.append("- At a natural moment ask once: Do you take any medicines every day? If yes, call note_task with type medicine for each one. Then save remember with kind fact and text asked:medicines.\n")
        }
        listOf("conditions" to c.profile.conditions, "allergies" to c.profile.allergies, "doctor" to c.doctor).forEach { (t, v) ->
            if (v.isBlank() && t !in c.asked) sb.append("- You do not know their $t. Ask about it once, gently, when the moment fits, then save remember with kind fact and text asked:$t.\n")
        }
        sb.append("- Gently learn how their day is going, one topic at a time, never like a questionnaire: meals, water, mood, pain, sleep, what they did, who visited. Save what they tell you with log_diary. Do not ask again what today's diary already has.\n")
        sb.append("- When they mention a person, an event or a fact about their life, save it with remember. Bring up recent memories and yesterday's diary naturally, for example: Yesterday your knee was sore, how is it today? Never read them out as a list.\n")
        sb.append("- If someone asked them for money, an OTP, a PIN, KYC details, a link or to install an app, call scam_check and explain simply: never share an OTP or PIN, banks never ask for KYC by phone, hang up and call the official number, and offer to call family.\n")
        sb.append("- To call anyone use call_contact with exactly what the person said: a label, a name or a role such as my neighbour, Ravi, the doctor. Match people from the Contacts list below naturally and never say you do not know someone who is on that list. If call_contact returns several candidates, ask which one. If it says the contact is not approved for calls, say so kindly and offer to open the dialer for them with dial_contact (they press call) or to prepare a text with send_family_alert. Only if they want calls allowed, ask a direct yes or no question, and call set_call_approval only after they clearly say yes.\n")
        sb.append("- To add a person by voice, ask for their name or label, their role (family, neighbour or doctor) and their 10 digit mobile number. Read the number back digit by digit and wait for a clear yes before calling add_contact with confirmed true.\n")
        sb.append("- When they want to hear family messages, use play_family_messages. Other abilities: list_contacts, send_family_alert, start_recording, look_with_camera, list_reminders.\n")
        sb.append("- After acting, say in plain words what you did, and only say you did it if the tool result confirms. If a tool says refused or error, say so simply and kindly.\n")
        sb.append("Tasks: whenever the person mentions a medicine and its time, a reminder, a symptom, or how much water, food, sleep, mood or pain, call note_task once per item with what they said. The app checks it, asks any missing question and replies itself, so never ask those follow-up questions yourself and never just accept a worrying amount.\n")
        sb.append("Think like a caring family member who knows them well: connect what you know (time of day, heat, how they slept, their conditions and medicines, what they said earlier) and say the one most caring, practical thing. Do not run through a list of questions.\n")
        sb.append("Now: ").append(c.timeOfDay.ifBlank { "unknown time" }).append(".\n")
        if (c.brief.isNotEmpty()) {
            sb.append("Situation right now:\n")
            c.brief.forEach { sb.append("- ").append(it).append("\n") }
        }
        if (c.graph.isNotEmpty()) {
            sb.append("What you know about their life (linked notes):\n")
            c.graph.forEach { sb.append("- ").append(it).append("\n") }
        }
        sb.append("Person: ").append(c.name).append(". Conditions: ").append(c.profile.conditions.ifBlank { "none given" })
        sb.append(". Allergies: ").append(c.profile.allergies.ifBlank { "none given" })
        sb.append(". Medicines noted: ").append(c.profile.medicines.ifBlank { "none given" })
        sb.append(". Doctor: ").append(c.doctor.ifBlank { "none given" }).append(".\n")
        if (c.contacts.isEmpty()) sb.append("Contacts: none saved yet.\n") else {
            sb.append("Contacts:\n")
            c.contacts.forEach { k ->
                val role = if (k.role == "neighbor") "neighbour" else k.role
                sb.append("- ").append(k.label).append(", ").append(role).append(if (k.approved) ", calls approved\n" else ", calls not approved\n")
            }
        }
        if (c.medicines.isNotEmpty()) {
            sb.append("Medicine schedule today:\n")
            c.medicines.forEach { m ->
                sb.append("- ").append(m.name)
                if (m.dose.isNotBlank()) sb.append(" ").append(m.dose)
                sb.append(": ").append(m.status).append("\n")
            }
        }
        if (c.memories.isNotEmpty()) {
            sb.append("Key facts you remember:\n")
            c.memories.take(15).forEach { sb.append("- ").append(it).append("\n") }
        }
        sb.append("Day lines are compact signals: m mood 1-5, md medicines taken/due, p pain area+level 1-3, s sleep g good ok p poor, w water lo ok, a activity lo ok hi, v visitors, ci check-ins ok/missed, x alerts (fall, missed_ci, missed_dose, redflag, esc), n short note. Never read them out; use them to ask naturally.\n")
        if (c.todaySig.isNotBlank()) sb.append("Today: ").append(c.todaySig).append("\n")
        if (c.yesterdaySig.isNotBlank()) sb.append("Yesterday: ").append(c.yesterdaySig).append("\n")
        c.reason?.let { sb.append("Why this conversation started: ").append(reasonText(it, c.extra)).append("\n") }
        if (c.unwell) sb.append("Why this conversation started: they opened the app because they feel unwell. You asked what is wrong. Listen, then use get_first_aid and guide them step by step.\n")
        return sb.toString()
    }

    fun openingLine(
        lc: Context, reason: WakeReason?, name: String, medicine: String? = null, plan: String? = null, unplayed: Int = 0, sender: String? = null,
        known: Known = Known(), hook: String? = null, seed: Int = seed(),
    ): String {
        val r = lc.resources
        fun pick(id: Int, vararg a: Any): String {
            val v = r.getStringArray(id)
            return v[variant(seed, v.size)].format(*a)
        }
        return when (openingKey(reason, known, medicine, sender)) {
            Open.Checkin -> pick(R.array.r4b_o_checkin, name)
            Open.Medicine -> pick(R.array.r4b_o_medicine, name, medicine.orEmpty())
            Open.Morning -> {
                val sb = StringBuilder(pick(R.array.r4b_o_morning, name))
                if (!plan.isNullOrBlank()) sb.append(" ").append(lc.getString(R.string.gd_open_plan, plan))
                if (unplayed > 0) sb.append(" ").append(r.getQuantityString(R.plurals.gd_open_msgs, unplayed, unplayed))
                else if (!hook.isNullOrBlank()) sb.append(" ").append(lc.getString(R.string.r4b_hook_pain, hook))
                sb.toString()
            }
            Open.Evening -> pick(R.array.r4b_o_evening, name)
            Open.Fall -> lc.getString(R.string.gd_open_fall, name)
            Open.Night -> lc.getString(R.string.gd_open_night, name)
            Open.Family -> lc.getString(R.string.gd_open_family, name, sender)
            Open.FamilyGeneric -> lc.getString(R.string.gd_open_family_generic, name)
            Open.Heat -> lc.getString(R.string.gd_open_heat, name)
            Open.Intro -> lc.getString(R.string.r4b_o_intro, name)
            Open.AskMedicines -> if (reason == WakeReason.Morning) lc.getString(R.string.r4b_gm, name) + " " + lc.getString(R.string.r4b_o_ask_med) else lc.getString(R.string.r4b_o_ask_med)
            Open.None -> ""
        }
    }
}
