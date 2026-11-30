package com.simha.app

import com.simha.app.llm.Agent
import com.simha.app.llm.ChatApi
import com.simha.app.llm.Completer
import com.simha.app.llm.Grounding
import com.simha.app.llm.Helper
import com.simha.app.llm.LlmConfig
import com.simha.app.llm.LlmException
import com.simha.app.llm.Msg
import com.simha.app.llm.ParsedReply
import com.simha.app.llm.PhotoResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeCompleter(val onCall: suspend (LlmConfig) -> String) : Completer {
    val models = mutableListOf<String>()
    val wiki = mutableListOf<Boolean>()
    override suspend fun complete(c: LlmConfig, messages: JsonArray, tools: JsonArray?): ParsedReply {
        models += c.model
        wiki += c.wiki
        return ParsedReply(onCall(c), emptyList())
    }
}

class HelperTest {
    private val sarvam = LlmConfig("https://api.sarvam.ai/v1", "k", "sarvam-105b")
    private val other = LlmConfig("https://api.openai.com/v1", "k", "gpt-4o")

    @Test
    fun photoUsesGemmaOnly() = runBlocking {
        val f = FakeCompleter { "3 tablets" }
        val r = Helper(f).readPhoto(sarvam, "count", "abc")
        assertEquals(PhotoResult.Ok("3 tablets"), r)
        assertEquals(listOf("gemma4"), f.models)
    }

    @Test
    fun photoFailureHasNoSarvamFallback() = runBlocking {
        val f = FakeCompleter { throw LlmException("HTTP 500") }
        assertEquals(PhotoResult.Failed, Helper(f).readPhoto(sarvam, "count", "abc"))
        assertEquals(listOf("gemma4"), f.models)
    }

    @Test
    fun photoTimeoutFails() = runBlocking {
        val f = FakeCompleter { delay(2000); "late" }
        assertEquals(PhotoResult.Failed, Helper(f, helperMs = 30).readPhoto(sarvam, "count", "abc"))
    }

    @Test
    fun photoOnOtherProviderUsesMainModel() = runBlocking {
        val f = FakeCompleter { "x" }
        assertEquals(PhotoResult.Ok("x"), Helper(f).readPhoto(other, "count", "abc"))
        assertTrue("gemma4" !in f.models)
    }

    @Test
    fun pageFallsBackToSarvamOnFailure() = runBlocking {
        val f = FakeCompleter { if (it.model == "gemma4") throw LlmException("HTTP 500") else "9 am" }
        val r = Helper(f).extractFromPage(sarvam, "long page", "opening time")!!
        assertEquals("9 am", r.text)
        assertFalse(r.usedHelper)
        assertEquals(listOf("gemma4", "sarvam-105b"), f.models)
    }

    @Test
    fun pageFallsBackToSarvamOnTimeout() = runBlocking {
        val f = FakeCompleter { if (it.model == "gemma4") { delay(2000); "late" } else "9 am" }
        val r = Helper(f, helperMs = 30).extractFromPage(sarvam, "long page", "opening time")!!
        assertEquals("9 am", r.text)
        assertEquals(listOf("gemma4", "sarvam-105b"), f.models)
    }

    @Test
    fun pageUsesGemmaWhenFast() = runBlocking {
        val f = FakeCompleter { "9 am" }
        val r = Helper(f).extractFromPage(sarvam, "long page", "opening time")!!
        assertTrue(r.usedHelper)
        assertEquals(listOf("gemma4"), f.models)
    }

    @Test
    fun pageSkipsGemmaForOtherProviders() = runBlocking {
        val f = FakeCompleter { "9 am" }
        Helper(f).extractFromPage(other, "long page", "opening time")
        assertEquals(listOf("gpt-4o"), f.models)
    }

    @Test
    fun secondCheckNeverForDoseQuestions() = runBlocking {
        val f = FakeCompleter { "x" }
        assertNull(Helper(f).secondCheck(sarvam, "what is the dose of paracetamol", "500 mg"))
        assertTrue(f.models.isEmpty())
    }

    @Test
    fun secondCheckGroundsAndFallsBack() = runBlocking {
        val f = FakeCompleter { if (it.model == "gemma4") throw LlmException("down") else "ok" }
        val r = Helper(f).secondCheck(sarvam, "why is the sky blue", "scattering")!!
        assertEquals("ok", r.text)
        assertEquals(listOf("gemma4", "sarvam-105b"), f.models)
        assertEquals(listOf(true, true), f.wiki)
    }

    @Test
    fun normalTurnNeverCallsGemma() = runBlocking {
        val f = FakeCompleter { "x" }
        val api = object : ChatApi {
            override suspend fun chat(messages: JsonArray, tools: JsonArray, onDelta: (String) -> Unit): ParsedReply {
                onDelta("Hello there.")
                return ParsedReply("Hello there.", emptyList())
            }
        }
        val out = Agent.run(api, { "sys" }, mutableListOf(Msg.user("hi")), FakeHostForHelper.host(), {}, {})
        assertEquals("Hello there.", out)
        assertTrue(f.models.isEmpty())
    }

    @Test
    fun groundingOnlyForGeneralQuestions() {
        assertTrue(Grounding.shouldGround(sarvam, "What is diabetes?"))
        assertTrue(Grounding.shouldGround(sarvam, "why is the sky blue"))
        assertTrue(Grounding.shouldGround(sarvam, "डायबिटीज़ क्या होता है"))
        assertTrue(Grounding.shouldGround(sarvam, "రక్తపోటు అంటే ఏమిటి"))
        assertTrue(Grounding.shouldGround(sarvam, "ಸಕ್ಕರೆ ಕಾಯಿಲೆ ಎಂದರೇನು"))
        assertTrue(Grounding.shouldGround(sarvam, "சர்க்கரை நோய் என்றால் என்ன"))
        assertFalse(Grounding.shouldGround(sarvam, "remind me at 5"))
        assertFalse(Grounding.shouldGround(sarvam, "what is my blood pressure"))
    }

    @Test
    fun groundingNeverForMedicineQuestions() {
        listOf(
            "what is the dose of metformin",
            "why should I stop taking my tablet",
            "what is paracetamol 500 mg for",
            "क्या है इस दवा की खुराक",
            "ఈ మాత్ర ఎందుకు",
            "இந்த மருந்து ஏன்",
            "ಈ ಮಾತ್ರೆ ಎಂದರೇನು",
            "what are the symptoms of dengue",
        ).forEach { assertFalse(it, Grounding.shouldGround(sarvam, it)) }
    }

    @Test
    fun groundingOnlyForSarvam() {
        assertFalse(Grounding.shouldGround(other, "what is diabetes"))
        assertTrue(Grounding.shouldGround(LlmConfig("https://api.sarvam.ai/v1", "k", "gemma4"), "what is diabetes"))
        assertFalse(Grounding.shouldGround(LlmConfig("https://api.sarvam.ai/v1", "k", "sarvam-m"), "what is diabetes"))
        assertTrue(Grounding.configFor(sarvam, "what is diabetes").wiki)
        assertFalse(Grounding.configFor(sarvam, "set an alarm").wiki)
        assertFalse(Grounding.configFor(other, "what is diabetes").wiki)
    }

    @Test
    fun prefixSpokenOnce() = runBlocking {
        val api = object : ChatApi {
            override suspend fun chat(messages: JsonArray, tools: JsonArray, onDelta: (String) -> Unit): ParsedReply {
                onDelta("It is a condition. It affects sugar.")
                return ParsedReply("It is a condition. It affects sugar.", emptyList())
            }
        }
        val spoken = mutableListOf<String>()
        val out = Agent.run(api, { "sys" }, mutableListOf(Msg.user("what is diabetes")), FakeHostForHelper.host(), { spoken += it }, {}, replyPrefix = "In general, from Wikipedia:")
        assertEquals("In general, from Wikipedia: It is a condition. It affects sugar.", out)
        assertEquals(2, spoken.size)
        assertTrue(spoken[0].startsWith("In general, from Wikipedia: "))
        assertFalse(spoken[1].contains("Wikipedia"))
    }
}

private object FakeHostForHelper {
    fun host(): com.simha.app.llm.ToolHost = java.lang.reflect.Proxy.newProxyInstance(
        com.simha.app.llm.ToolHost::class.java.classLoader,
        arrayOf(com.simha.app.llm.ToolHost::class.java),
    ) { _, m, _ -> throw IllegalStateException("host called: " + m.name) } as com.simha.app.llm.ToolHost
}
