package com.simha.app.llm

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonArray

interface Completer {
    suspend fun complete(c: LlmConfig, messages: JsonArray, tools: JsonArray?): ParsedReply
}

sealed class PhotoResult {
    data class Ok(val text: String) : PhotoResult()
    object Failed : PhotoResult()
}

data class HelperText(val text: String, val usedHelper: Boolean)

class Helper(private val client: Completer, private val helperMs: Long = 8_000, private val mainMs: Long = 25_000) {
    fun available(c: LlmConfig): Boolean = c.configured && Grounding.isSarvam(c)

    private fun helperCfg(c: LlmConfig, wiki: Boolean = false) = c.copy(model = Grounding.HELPER_MODEL, wiki = wiki)

    private suspend fun attempt(ms: Long, c: LlmConfig, msgs: JsonArray): String? = try {
        withTimeoutOrNull(ms) { client.complete(c, msgs, null).content?.trim()?.takeIf { it.isNotEmpty() } }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    suspend fun readPhoto(c: LlmConfig, question: String, jpegBase64: String): PhotoResult {
        if (!c.configured) return PhotoResult.Failed
        val msgs = JsonArray(
            listOf(
                Msg.system("Describe only what is visible in the photo, briefly and plainly. Read printed text exactly. Do not diagnose or advise."),
                Msg.userWithImage(question, jpegBase64),
            )
        )
        val t = (if (available(c)) attempt(helperMs, helperCfg(c), msgs) else attempt(mainMs, c.copy(wiki = false), msgs))
            ?: return PhotoResult.Failed
        return PhotoResult.Ok(t)
    }

    suspend fun extractFromPage(c: LlmConfig, pageText: String, ask: String): HelperText? {
        val msgs = JsonArray(
            listOf(
                Msg.system("Extract only what the request asks for from the web page text. Be brief and exact. If it is not on the page, say it is not there."),
                Msg.user("Request: " + ask + "\n\nPage:\n" + pageText.take(12_000)),
            )
        )
        if (available(c)) attempt(helperMs, helperCfg(c), msgs)?.let { return HelperText(it, true) }
        return attempt(mainMs, c.copy(wiki = false), msgs)?.let { HelperText(it, false) }
    }

    suspend fun secondCheck(c: LlmConfig, question: String, draft: String): HelperText? {
        if (!Grounding.shouldGround(c, question)) return null
        val msgs = JsonArray(
            listOf(
                Msg.system("Check the draft answer against general knowledge. Reply with a short corrected answer if it is wrong, or the same answer if it is right. No diagnosis, no doses."),
                Msg.user("Question: " + question + "\nDraft: " + draft),
            )
        )
        attempt(helperMs, helperCfg(c, wiki = true), msgs)?.let { return HelperText(it, true) }
        return attempt(mainMs, c.copy(wiki = true), msgs)?.let { HelperText(it, false) }
    }

    companion object {
        const val PHOTO_FAIL_KEY = "ai_photo_fail"
    }
}
