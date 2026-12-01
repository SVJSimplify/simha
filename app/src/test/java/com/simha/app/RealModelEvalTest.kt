package com.simha.app

import com.simha.app.care.ToolIndex
import com.simha.app.llm.Guardian
import com.simha.app.llm.GuardianContext
import com.simha.app.llm.SimhaTools
import com.simha.app.logic.MedicalProfile
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URL

class RealModelEvalTest {
    private val base = System.getenv("SIMHA_EVAL_BASE").orEmpty().trimEnd('/')
    private val key = System.getenv("SIMHA_EVAL_KEY").orEmpty()
    private val model = System.getenv("SIMHA_EVAL_MODEL").orEmpty()

    private val brief = listOf(
        "Now: Tuesday 1 December 2026, 10:00",
        "Reminders and alarms set (3): ref aaaa11: take sugar tablet (reminder), 17:00, every day, next today; ref bbbb22: call Ravi (reminder), 09:00, once on 2026-12-02, next tomorrow; ref cccc33: drink water (reminder), 15:00, every day, next today",
        "Reminder last made or changed: ref bbbb22 (call Ravi)",
    )

    private val cases = listOf(
        "Remind me every day at 9 pm to take my BP tablet" to setOf("note_task"),
        "Move the sugar tablet reminder to 6 pm" to setOf("change_reminder"),
        "Change it to 10 am" to setOf("change_reminder"),
        "Cancel the water reminder" to setOf("cancel_reminder"),
        "What reminders do I have?" to setOf("list_reminders", "find_items"),
        "I have an eye check-up at Apollo on Friday at 11" to setOf("add_appointment"),
        "Note that the spare key is under the flower pot" to setOf("add_note"),
        "Remind me to check my sugar 30 minutes after lunch" to setOf("remind_after"),
        "Undo that" to setOf("undo_last"),
        "Send Ravi a WhatsApp that I reached home" to setOf("send_message"),
        "रोज़ रात 9 बजे दवा याद दिलाना" to setOf("note_task"),
        "నీళ్ల రిమైండర్ రద్దు చేయి" to setOf("cancel_reminder"),
    )

    private fun call(user: String): String? {
        val sys = Guardian.systemPrompt(GuardianContext("Ravi", "en", MedicalProfile(), brief = brief))
        val tools = SimhaTools.definitionsFor(ToolIndex.select(user, emptySet()) + listOf("list_reminders", "send_message", "add_appointment", "add_note"))
        val body = buildJsonObject {
            put("model", model)
            put("messages", buildJsonArray {
                add(buildJsonObject { put("role", "system"); put("content", sys) })
                add(buildJsonObject { put("role", "user"); put("content", user) })
            })
            put("tools", tools)
            put("temperature", 0.0)
        }.toString()
        val c = URL("$base/chat/completions").openConnection() as HttpURLConnection
        c.requestMethod = "POST"
        c.connectTimeout = 20_000
        c.readTimeout = 90_000
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json")
        c.setRequestProperty("Authorization", "Bearer $key")
        c.setRequestProperty("api-subscription-key", key)
        c.outputStream.use { it.write(body.toByteArray()) }
        val text = (if (c.responseCode in 200..299) c.inputStream else c.errorStream).bufferedReader().readText()
        val msg = Json.parseToJsonElement(text).jsonObject["choices"]?.jsonArray?.firstOrNull()?.jsonObject?.get("message")?.jsonObject ?: return null
        val calls = msg["tool_calls"] as? JsonArray ?: return null
        return calls.firstOrNull()?.jsonObject?.get("function")?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
    }

    @Test
    fun realModelPicksTheRightTool() {
        assumeTrue("Set SIMHA_EVAL_BASE, SIMHA_EVAL_KEY and SIMHA_EVAL_MODEL to run", base.isNotEmpty() && key.isNotEmpty() && model.isNotEmpty())
        val results = cases.map { (say, want) ->
            val got = runCatching { call(say) }.getOrNull()
            println("REAL-EVAL " + (if (got in want) "ok  " else "FAIL") + " | " + say + " -> " + got + " (want " + want.joinToString("/") + ")")
            got in want
        }
        val score = 100 * results.count { it } / results.size
        println("REAL-EVAL score " + score + "%")
        assertTrue("Real model tool choice $score% below 80%", score >= 80)
    }
}
