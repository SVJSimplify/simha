package com.simha.app

import com.simha.app.care.Counts
import com.simha.app.care.StockCmd
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CountsTest {
    private val names = listOf("Metformin", "Amlodipine", "मेटफॉर्मिन")

    @Test
    fun englishSetCount() {
        assertEquals(StockCmd.Have("Metformin", 30), Counts.parse("I have 30 tablets of Metformin", names))
        assertEquals(StockCmd.Have(null, 30), Counts.parse("I have 30 tablets left", names))
        assertEquals(StockCmd.Have("Metformin", 20), Counts.parse("I have 2 strips of 10 of Metformin", names))
        assertEquals(StockCmd.Have("Amlodipine", 20), Counts.parse("I bought 2 strips of 10 tablets of Amlodipine", names))
        assertEquals(StockCmd.Have(null, 20, true), Counts.parse("I bought 2 strips", names))
    }

    @Test
    fun englishSpokenNumbers() {
        assertEquals(StockCmd.Have("Metformin", 30), Counts.parse("I have thirty tablets of Metformin", names))
        assertEquals(StockCmd.Have(null, 25), Counts.parse("I have twenty five tablets left", names))
        assertEquals(StockCmd.Delta(null, -5), Counts.parse("I lost five", names))
        assertEquals(StockCmd.Delta(null, -2, true), Counts.parse("I took two", names))
    }

    @Test
    fun englishAdjustAndRestock() {
        assertEquals(StockCmd.Delta(null, -2, true), Counts.parse("I took 2", names))
        assertEquals(StockCmd.Delta(null, -5), Counts.parse("I lost 5", names))
        assertEquals(StockCmd.Delta("Amlodipine", -2, true), Counts.parse("I took 2 tablets of Amlodipine", names))
        assertEquals(StockCmd.Bought("Metformin"), Counts.parse("I bought Metformin", names))
    }

    @Test
    fun hindi() {
        assertEquals(StockCmd.Have(null, 30), Counts.parse("मेरे पास 30 गोली हैं", names))
        assertEquals(StockCmd.Have(null, 30), Counts.parse("मेरे पास तीस गोली हैं", names))
        assertEquals(StockCmd.Have(null, 30), Counts.parse("मेरे पास ३० गोली हैं", names))
        assertEquals(StockCmd.Delta(null, -2, true), Counts.parse("मैंने 2 गोली खाई", names))
        assertEquals(StockCmd.Delta(null, -5), Counts.parse("मैंने 5 गोलियाँ खो दीं", names))
        assertEquals(StockCmd.Bought("मेटफॉर्मिन"), Counts.parse("मैंने मेटफॉर्मिन खरीदी", names))
    }

    @Test
    fun telugu() {
        assertEquals(StockCmd.Have(null, 30), Counts.parse("నా దగ్గర 30 మాత్రలు ఉన్నాయి", names))
        assertEquals(StockCmd.Have(null, 30), Counts.parse("నా దగ్గర ముప్పై మాత్రలు ఉన్నాయి", names))
        assertEquals(StockCmd.Delta(null, -5), Counts.parse("5 మాత్రలు పోగొట్టుకున్నాను", names))
        assertEquals(StockCmd.Delta(null, -2, true), Counts.parse("నేను 2 మాత్రలు వేసుకున్నా", names))
    }

    @Test
    fun kannada() {
        assertEquals(StockCmd.Have(null, 30), Counts.parse("ನನ್ನ ಬಳಿ 30 ಮಾತ್ರೆಗಳು ಇವೆ", names))
        assertEquals(StockCmd.Have(null, 30), Counts.parse("ನನ್ನ ಬಳಿ ಮೂವತ್ತು ಮಾತ್ರೆಗಳು ಇವೆ", names))
        assertEquals(StockCmd.Delta(null, -5), Counts.parse("5 ಮಾತ್ರೆ ಕಳೆದುಕೊಂಡೆ", names))
    }

    @Test
    fun tamil() {
        assertEquals(StockCmd.Have(null, 30), Counts.parse("என்னிடம் 30 மாத்திரை இருக்கு", names))
        assertEquals(StockCmd.Have(null, 30), Counts.parse("என்னிடம் முப்பது மாத்திரை இருக்கு", names))
        assertEquals(StockCmd.Delta(null, -5), Counts.parse("5 மாத்திரை தொலைத்தேன்", names))
        assertEquals(StockCmd.Delta(null, -2, true), Counts.parse("நான் 2 மாத்திரை எடுத்துக்கொண்டேன்", names))
    }

    @Test
    fun spokenNumbersInEveryLanguage() {
        assertEquals(25, Counts.number("twenty five"))
        assertEquals(25, Counts.number("पच्चीस"))
        assertEquals(25, Counts.number("ఇరవై ఐదు"))
        assertEquals(25, Counts.number("ಇಪ್ಪತ್ತು ಐದು"))
        assertEquals(25, Counts.number("இருபது ஐந்து"))
        assertEquals(12, Counts.number("about 12 tablets"))
        assertEquals(25, Counts.number("२५"))
        assertEquals(100, Counts.number("one hundred"))
        assertEquals(0, Counts.number("none"))
        assertEquals(20, Counts.number("2 strips of 10"))
        assertEquals(20, Counts.number("2 strips"))
        assertNull(Counts.number("hello there"))
    }

    @Test
    fun ignoresOrdinaryTalk() {
        assertNull(Counts.parse("I have a headache", names))
        assertNull(Counts.parse("I have 3 grandchildren", names))
        assertNull(Counts.parse("I took my medicine", names))
        assertNull(Counts.parse("How many tablets do I have?", names))
        assertNull(Counts.parse("set an alarm for 5", names))
        assertNull(Counts.parse("remind me in 2 hours", names))
        assertNull(Counts.parse("I bought vegetables", names))
    }

    @Test
    fun matchesNamesLoosely() {
        assertEquals("Metformin", Counts.matchName("the metformin one", names))
        assertEquals("Amlodipine", Counts.matchName("amlodip please", names))
        assertNull(Counts.matchName("the white one", names))
    }
}
