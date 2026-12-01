package com.simha.app

import com.simha.app.agenda.AgendaItem
import com.simha.app.agenda.Rule
import com.simha.app.care.Pick
import com.simha.app.care.Repeat
import com.simha.app.care.TaskResolver
import com.simha.app.intent.Cmd
import com.simha.app.intent.Parser
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class EvalTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2026, 12, 1, 10, 0, 0, 0, zone)
    private val t10 = LocalTime.of(10, 0)

    private data class Case(val lang: String, val say: String, val ok: () -> Boolean)

    private val items = listOf(
        AgendaItem("aaaa1111-0", "reminder", "take sugar tablet", "17:00", Rule.DAILY, "", 0, true, 0),
        AgendaItem("bbbb2222-0", "reminder", "call Ravi", "09:00", Rule.ONCE, "2026-12-02", 0, true, 0),
        AgendaItem("cccc3333-0", "reminder", "drink water", "15:00", Rule.DAILY, "", 0, true, 0),
        AgendaItem("dddd4444-0", "reminder", "दवा लेना", "20:00", Rule.DAILY, "", 0, true, 0),
        AgendaItem("eeee5555-0", "reminder", "మందు వేసుకోవాలి", "21:30", Rule.DAILY, "", 0, true, 0),
        AgendaItem("ffff6666-0", "alarm", "", "06:00", Rule.DAILY, "", 0, true, 0),
    )

    private fun pick(s: String, recent: List<String> = emptyList()) = TaskResolver.resolve(s, items, recent, t10)
    private fun one(s: String, id: String, recent: List<String> = emptyList()) = (pick(s, recent) as? Pick.One)?.item?.id?.startsWith(id) == true
    private fun local(s: String) = Parser.parse(s, now)
    private fun toAssistant(s: String) = Parser.parse(s, now) == null
    private fun rule(s: String, r: String) = Repeat.parse(s, now)?.first == r

    private val cases = listOf(
        Case("en", "remind me to take my tablet at 8 pm") { local("remind me to take my tablet at 8 pm") is Cmd.Remind },
        Case("en", "cancel my 5 pm reminder") { toAssistant("cancel my 5 pm reminder") },
        Case("en", "change the water reminder to 4") { toAssistant("change the water reminder to 4") },
        Case("en", "what reminders do i have") { toAssistant("what reminders do i have") },
        Case("en", "set a reminder at 9 to turn off the gas") { local("set a reminder at 9 to turn off the gas") is Cmd.Remind },
        Case("en", "change my alarm to 7") { toAssistant("change my alarm to 7") },
        Case("hi", "दवा वाला रिमाइंडर हटाओ") { toAssistant("दवा वाला रिमाइंडर हटाओ") },
        Case("hi", "शाम 6 बजे दवाई याद दिला दो") { local("शाम 6 बजे दवाई याद दिला दो") is Cmd.Remind },
        Case("te", "రిమైండర్ రద్దు చేయి") { toAssistant("రిమైండర్ రద్దు చేయి") },
        Case("te", "రోజూ ఉదయం 9 గంటలకు మందు గుర్తు చెయ్") { (local("రోజూ ఉదయం 9 గంటలకు మందు గుర్తు చెయ్") as? Cmd.Remind)?.rule == Rule.DAILY },

        Case("en", "repeat: every day") { rule("every day", Rule.DAILY) },
        Case("en", "repeat: once a day") { rule("once a day", Rule.DAILY) },
        Case("en", "repeat: weekdays") { rule("weekdays", Rule.WEEKDAYS) },
        Case("en", "repeat: every 6 hours") { rule("every 6 hours", Rule.hours(6)) },
        Case("en", "repeat: tomorrow") { Repeat.parse("tomorrow", now) == (Rule.ONCE to "2026-12-02") },
        Case("en", "repeat: once a week asks") { Repeat.parse("once a week", now) == null },
        Case("hi", "repeat: रोज़") { rule("रोज़", Rule.DAILY) },
        Case("hi", "repeat: दिन में दो बार") { rule("दिन में दो बार", Rule.DAILY) },
        Case("hi", "repeat: दिन में 2 बजे is not daily") { Repeat.parse("दिन में 2 बजे", now) == null },
        Case("hi", "repeat: कल") { Repeat.parse("कल", now)?.second == "2026-12-02" },
        Case("te", "repeat: రోజూ") { rule("రోజూ", Rule.DAILY) },
        Case("te", "repeat: రోజుకు ఒక్కసారి") { rule("రోజుకు ఒక్కసారి", Rule.DAILY) },
        Case("te", "repeat: రేపు") { Repeat.parse("రేపు", now)?.second == "2026-12-02" },
        Case("kn", "repeat: ಪ್ರತಿದಿನ") { rule("ಪ್ರತಿದಿನ", Rule.DAILY) },
        Case("kn", "repeat: ನಾಳೆ") { Repeat.parse("ನಾಳೆ", now)?.second == "2026-12-02" },
        Case("ta", "repeat: தினமும்") { rule("தினமும்", Rule.DAILY) },
        Case("ta", "repeat: நாளை") { Repeat.parse("நாளை", now)?.second == "2026-12-02" },

        Case("en", "pick: it (just made)") { one("it", "bbbb", listOf("bbbb2222-0")) },
        Case("en", "pick: the one I just set") { one("the one I just set", "cccc", listOf("cccc3333-0")) },
        Case("en", "pick: the 5 pm one") { one("the 5 pm one", "aaaa") },
        Case("en", "pick: sugar tablet") { one("sugar tablet", "aaaa") },
        Case("en", "pick: water") { one("water", "cccc") },
        Case("en", "pick: the Ravi one") { one("the Ravi one", "bbbb") },
        Case("en", "pick: 9 o'clock") { one("9 o'clock", "bbbb") },
        Case("en", "pick: 17:00") { one("17:00", "aaaa") },
        Case("en", "pick: stale ref is none") { pick("3fa8c1") == Pick.None },
        Case("en", "pick: unknown is none") { pick("dentist") == Pick.None },
        Case("hi", "pick: दवा वाला") { one("दवा वाला", "dddd") },
        Case("hi", "pick: वो") { one("वो", "dddd", listOf("dddd4444-0")) },
        Case("te", "pick: మందు") { one("మందు", "eeee") },
        Case("te", "pick: అది") { one("అది", "eeee", listOf("eeee5555-0")) },
        Case("kn", "pick: ಅದು") { one("ಅದು", "aaaa", listOf("aaaa1111-0")) },
        Case("ta", "pick: அது") { one("அது", "cccc", listOf("cccc3333-0")) },
    )

    @Test
    fun conversationEval() {
        val fails = cases.filter { c -> !runCatching { c.ok() }.getOrDefault(false) }
        val score = 100 * (cases.size - fails.size) / cases.size
        val byLang = cases.groupBy { it.lang }.mapValues { (_, l) -> l.count { it !in fails } to l.size }
        println("EVAL score " + score + "% (" + (cases.size - fails.size) + "/" + cases.size + ") " + byLang.entries.joinToString(" ") { it.key + "=" + it.value.first + "/" + it.value.second })
        fails.forEach { println("EVAL fail [" + it.lang + "] " + it.say) }
        assertTrue("Eval score " + score + "% below 90%: " + fails.joinToString("; ") { it.say }, score >= 90)
    }
}
