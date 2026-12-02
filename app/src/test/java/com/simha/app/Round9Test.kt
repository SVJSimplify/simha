package com.simha.app

import com.simha.app.care.Phrase
import com.simha.app.intent.Cmd
import com.simha.app.intent.Parser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class Round9Test {
    private val now = ZonedDateTime.of(2026, 12, 2, 22, 4, 0, 0, ZoneId.of("Asia/Kolkata"))

    @Test fun cleansFillersAndTime() {
        assertEquals("take apples", Phrase.clean("uh, can you also take apples"))
        assertEquals("take almonds", Phrase.clean("remind me to take almonds at 7 pm"))
        assertEquals("almonds", Phrase.clean("almonds"))
        assertEquals("check sugar", Phrase.clean("please check sugar?"))
    }

    @Test fun keepsMeaningfulWords() {
        assertEquals("call Ravi about the bank", Phrase.clean("call Ravi about the bank"))
        assertEquals("to", Phrase.clean("to"))
    }

    @Test fun spokenReminderGetsCleanText() {
        val c = Parser.parse("uh, can you also remind me to take apples five p.m.?", now)
        assertTrue(c is Cmd.Remind)
        val w = (c as Cmd.Remind).what.lowercase()
        assertTrue(w, w.contains("apples"))
        assertFalse(w, w.contains("can you") || w.contains("also") || w.contains("remind"))
    }

    @Test fun habitsAskAboutRepeat() {
        assertTrue(Phrase.isHabit("Take almonds"))
        assertTrue(Phrase.isHabit("Drink water"))
        assertFalse(Phrase.isHabit("Call the plumber"))
    }

    @Test fun alarmOffCancelsNotCreates() {
        assertTrue(Parser.parse("off my alarm", now) is Cmd.AlarmCancel)
        assertTrue(Parser.parse("turn my alarm off", now) is Cmd.AlarmCancel)
    }

    @Test fun unclearAlarmGoesToAssistant() {
        assertFalse(Parser.parse("what about my alarm", now) is Cmd.Alarm)
    }
}
