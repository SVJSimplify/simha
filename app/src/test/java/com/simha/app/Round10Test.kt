package com.simha.app

import com.simha.app.voice.EpState
import com.simha.app.voice.Endpointer
import com.simha.app.voice.Patience
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Round10Test {
    @Test fun unfinishedSentencesKeepListening() {
        assertTrue(Patience.trailing("remind me to take my tablets and"))
        assertTrue(Patience.trailing("I want to, uh"))
        assertTrue(Patience.trailing("call my son,"))
        assertFalse(Patience.trailing("remind me to take almonds at 7."))
        assertFalse(Patience.trailing("yes"))
    }

    @Test fun learnedPauseStaysInRange() {
        assertEquals(2700, Patience.nextPause(2500))
        assertEquals(3500, Patience.nextPause(3500))
    }

    @Test fun longTalkIsNotCutAt25Seconds() {
        val e = Endpointer()
        repeat(8) { e.feed(50.0) }
        var s = EpState.Waiting
        repeat(1500) { if (s == EpState.Waiting) s = e.feed(3000.0) }
        assertEquals(EpState.Waiting, s)
    }

    @Test fun finishedSpeechEndsAfterPause() {
        val e = Endpointer(silenceMs = 2500)
        repeat(8) { e.feed(50.0) }
        repeat(30) { e.feed(3000.0) }
        var n = 0
        var s = EpState.Waiting
        while (s == EpState.Waiting && n < 200) { s = e.feed(40.0); n++ }
        assertEquals(EpState.Done, s)
        assertTrue(n <= 90)
    }
}
