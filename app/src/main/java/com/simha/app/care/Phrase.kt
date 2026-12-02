package com.simha.app.care

object Phrase {
    private val lead = listOf(
        "uh", "um", "umm", "er", "hmm", "ok", "okay", "so", "and", "also", "hey", "simha", "please", "kindly", "just",
        "can you", "could you", "would you", "will you", "can u", "pls", "plz",
        "remind me to", "remind me", "set a reminder to", "set a reminder for", "set reminder to", "reminder to", "reminder for", "a reminder to",
        "i want to", "i need to", "i have to", "i should", "tell me to", "ask me to", "for me to", "me to", "to",
        "i will remind you to", "remind you to",
        "जरा", "ज़रा", "भी", "प्लीज़", "मुझे", "याद दिलाना", "याद दिला दो", "కూడా", "దయచేసి", "నాకు", "ಸಹ", "ದಯವಿಟ್ಟು", "ನನಗೆ", "கூட", "தயவுசெய்து", "எனக்கு",
    ).sortedByDescending { it.length }
    private val tail = listOf(
        "please", "also", "too", "for me", "okay", "ok", "right", "na", "ना", "भी", "प्लीज़", "కూడా", "ಸಹ", "கூட",
        "at", "on", "by", "around", "about", "today", "tonight", "tomorrow", "every day", "daily", "morning", "evening", "night", "afternoon",
    ).sortedByDescending { it.length }
    private val timeBits = Regex("(?i)(?<![\\p{L}\\d])(\\d{1,2}([:.]\\d{2})?\\s*(a\\.?m\\.?|p\\.?m\\.?)?|(one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve)\\s*(o'?clock|a\\.?m\\.?|p\\.?m\\.?)|a\\.m\\.?|p\\.m\\.?|am|pm|o'?clock)(?=\\s|$|[,.?!])")

    private fun ascii(w: String) = w.all { it.code < 0x80 }

    private fun startsWith(s: String, w: String): Boolean {
        if (!s.lowercase().startsWith(w)) return false
        if (s.length == w.length) return true
        return !ascii(w) || !s[w.length].isLetterOrDigit()
    }

    private fun endsWith(s: String, w: String): Boolean {
        if (!s.lowercase().endsWith(w)) return false
        if (s.length == w.length) return true
        return !ascii(w) || !s[s.length - w.length - 1].isLetterOrDigit()
    }

    private fun trimPunct(s: String) = s.trim().trim(',', '.', '?', '!', '।', ':', ';', '-', '"', '\'').trim()

    fun clean(raw: String): String {
        var s = trimPunct(raw.replace(timeBits, " ").replace(Regex("\\s+"), " "))
        var changed = true
        while (changed && s.isNotEmpty()) {
            changed = false
            lead.firstOrNull { startsWith(s, it) && s.length > it.length }?.let { w -> s = trimPunct(s.substring(w.length)); changed = true }
            tail.firstOrNull { endsWith(s, it) && s.length > it.length }?.let { w -> s = trimPunct(s.substring(0, s.length - w.length)); changed = true }
        }
        if (s.isBlank()) s = trimPunct(raw)
        return s
    }

    private val habit = Regex("(?i)(?<![a-z])(take|eat|drink|have|walk|exercise|yoga|pray|water|tablet|pill|medicine|almonds?|nuts|fruits?|milk|juice|sugar|bp)(?![a-z])|खा|पी|दवा|लेना|తిను|తాగు|మందు|వేసుకో|ತಿನ್ನು|ಕುಡಿ|ಔಷಧ|சாப்பிடு|குடி|மருந்து")

    fun isHabit(what: String): Boolean = habit.containsMatchIn(what)
}
