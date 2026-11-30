package com.simha.app.llm

object Grounding {
    const val HELPER_MODEL = "gemma4"

    private val ask = listOf(
        "what is", "what are", "what does", "why is", "why are", "why do", "why does", "why ",
        "kya hota hai", "kya hota", "kya hai", "kyun", "kyon", "क्या होता", "क्या है", "क्यों",
        "అంటే ఏమిటి", "అంటే ఏంటి", "ఏమిటి", "ఎందుకు",
        "ಎಂದರೇನು", "ಎಂದರೆ ಏನು", "ಏಕೆ", "ಯಾಕೆ",
        "என்றால் என்ன", "ஏன்",
    )

    private val personal = listOf(
        " my ", "mera ", "meri ", "mere ", "मेरा", "मेरी", "मेरे", "నా ", "నాకు", "ನನ್ನ", "ನನಗೆ", "என் ", "எனக்கு",
    )

    private val blocked = listOf(
        "medicine", "medication", "tablet", "pill", "dose", "dosage", "prescri", "injection", "insulin", "antibiotic",
        "stop taking", "stop my", "skip", "diagnos", "symptom", "do i have", "should i take", "can i take", "overdose", "side effect",
        "dawai", "dawa", "goli", "khurak", "दवा", "गोली", "खुराक", "डोज", "टैबलेट", "बंद कर", "लक्षण", "बीमारी हो",
        "మందు", "మాత్ర", "డోసు", "ఆపేయ", "లక్షణ",
        "ಔಷಧ", "ಮಾತ್ರೆ", "ಡೋಸ್", "ನಿಲ್ಲಿಸ", "ಲಕ್ಷಣ",
        "மருந்து", "மாத்திரை", "டோஸ்", "நிறுத்த", "அறிகுறி",
    )

    private val unit = Regex("""\b\d+\s*(mg|ml|mcg|iu|units?)\b|\b(mg|ml|mcg)\b""")

    fun isSarvam(c: LlmConfig): Boolean {
        if (!c.baseUrl.contains("sarvam", ignoreCase = true)) return false
        val m = c.model.trim().lowercase()
        return m.contains("105b") || m.startsWith(HELPER_MODEL)
    }

    fun isGeneralQuestion(text: String): Boolean {
        val t = " " + text.lowercase().trim() + " "
        if (t.isBlank()) return false
        if (blocked.any { it in t } || unit.containsMatchIn(t)) return false
        if (personal.any { it in t }) return false
        return ask.any { it in t }
    }

    fun shouldGround(c: LlmConfig, text: String): Boolean = isSarvam(c) && isGeneralQuestion(text)

    fun configFor(c: LlmConfig, text: String): LlmConfig = if (shouldGround(c, text)) c.copy(wiki = true) else c.copy(wiki = false)

    fun prefixFor(c: LlmConfig, text: String, prefix: String): String? = if (shouldGround(c, text) && prefix.isNotBlank()) prefix else null
}
