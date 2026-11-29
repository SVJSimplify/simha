package com.simha.app

import com.simha.app.intent.Offer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OffersTest {
    @Test
    fun detectsSituations() {
        assertEquals(Offer.Sleep, Offer.detect("ok I am going to sleep now"))
        assertEquals(Offer.Sleep, Offer.detect("मैं सोने जा रहा हूँ"))
        assertEquals(Offer.Lonely, Offer.detect("I feel lonely today"))
        assertEquals(Offer.Heat, Offer.detect("it is very hot"))
        assertEquals(Offer.Out, Offer.detect("I am going out"))
        assertEquals(Offer.Awake, Offer.detect("I can't sleep"))
        assertNull(Offer.detect("what time is it"))
        assertNull(Offer.detect("are you going to sleep?"))
    }

    @Test
    fun readsAnswers() {
        assertEquals(true, Offer.answer("yes please"))
        assertEquals(true, Offer.answer("हाँ"))
        assertEquals(true, Offer.answer("sure go ahead"))
        assertEquals(false, Offer.answer("no"))
        assertEquals(false, Offer.answer("not now"))
        assertEquals(false, Offer.answer("వద్దు"))
        assertNull(Offer.answer("tell me about the weather in Hyderabad tomorrow morning please"))
    }
}
