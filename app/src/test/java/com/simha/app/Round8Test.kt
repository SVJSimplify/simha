package com.simha.app

import com.simha.app.care.Counts
import com.simha.app.care.Refill
import com.simha.app.care.Repeat
import com.simha.app.care.Routines
import com.simha.app.care.Triggers
import com.simha.app.wake.Wake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Round8Test {
    @Test
    fun fusedSpokenNumbers() {
        assertTrue(Counts.clean("ముప్పైరెండు మాత్రలు").startsWith("32"))
        assertTrue(Counts.clean("ఇరవైఐదు").startsWith("25"))
        assertTrue(Counts.clean("ಮೂವತ್ತೆರಡು ಮಾತ್ರೆ").startsWith("32"))
        assertTrue(Counts.clean("ಇಪ್ಪತ್ಮೂರು").startsWith("23"))
        assertTrue(Counts.clean("ಇಪ್ಪತ್ತೊಂದು").startsWith("21"))
        assertTrue(Counts.clean("முப்பத்திரண்டு மாத்திரை").startsWith("32"))
        assertTrue(Counts.clean("இருபத்தைந்து").startsWith("25"))
        assertTrue(Counts.clean("thirty two tablets").startsWith("32"))
    }

    @Test
    fun halfTablets() {
        assertTrue(Refill.isHalf("half tablet"))
        assertTrue(Refill.isHalf("1/2 tablet"))
        assertTrue(Refill.isHalf("ಅರ್ಧ ಮಾತ್ರೆ"))
        assertTrue(Refill.isHalf("आधी गोली"))
        assertFalse(Refill.isHalf("1 tablet"))
        assertFalse(Refill.isHalf("12 mg"))
        assertFalse(Refill.isHalf("1 1/2 tablet"))
        assertFalse(Refill.isHalf("one and a half tablets"))
        assertEquals(10, Refill.state(10, "half tablet", 2, false, null).daysLeft)
        assertEquals(5, Refill.state(10, "1 tablet", 2, false, null).daysLeft)
        assertEquals(10 to 1, Refill.consumeHalf(10, 0))
        assertEquals(9 to 0, Refill.consumeHalf(10, 1))
        assertEquals(0 to 0, Refill.consumeHalf(0, 1))
    }

    @Test
    fun noReplyTriggers() {
        assertEquals("event:noreply:any:30", Triggers.rule("no reply", 0, emptyList()))
        assertEquals("event:noreply:any:15", Triggers.rule("if I don't answer", 15, listOf("Metformin")))
        assertEquals("event:noreply:any:20", Triggers.rule("जवाब न दूँ तो", 20, emptyList()))
        assertEquals("noreply", Triggers.parse("event:noreply:any:30")!!.type)
        assertEquals("if no reply within 30 min", Repeat.spoken("event:noreply:any:30", ""))
        assertFalse(Triggers.matches("event:noreply:any:30", "meal", "any"))
    }

    @Test
    fun routineHintCooldown() {
        val now = 2_000_000_000_000L
        assertTrue(Routines.hintDue(0L, now))
        assertFalse(Routines.hintDue(now - 24 * 3_600_000L, now))
        assertTrue(Routines.hintDue(now - 15L * 24 * 3_600_000L, now))
    }

    @Test
    fun legacyAlarmWindow() {
        val since = 1_000_000L
        assertFalse(Wake.legacyDue(since, since + 47 * 3_600_000L, false))
        assertTrue(Wake.legacyDue(since, since + 48 * 3_600_000L, false))
        assertFalse(Wake.legacyDue(since, since + 100 * 3_600_000L, true))
        assertFalse(Wake.legacyDue(0L, since, false))
    }
}
