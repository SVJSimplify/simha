package com.simha.app.intent

enum class Offer(val words: List<String>, val commands: List<String>) {
    Sleep(
        listOf("going to sleep", "go to sleep", "going to bed", "good night", "goodnight", "sleep now", "sone ja", "so raha", "so rahi", "सोने जा", "सो रहा", "सो रही", "शुभ रात्रि", "నిద్రపోతున్నా", "నిద్రపోతా", "పడుకుంటా", "శుభ రాత్రి", "ಮಲಗುತ್ತೇನೆ", "ನಿದ್ದೆ ಮಾಡುತ್ತೇನೆ", "ಶುಭ ರಾತ್ರಿ", "தூங்கப் போகிறேன்", "தூங்க போறேன்", "இனிய இரவு"),
        listOf("turn on do not disturb", "set alarm for {morning}"),
    ),
    Awake(
        listOf("can't sleep", "cannot sleep", "not able to sleep", "no sleep", "neend nahi", "नींद नहीं", "నిద్ర రావడం లేదు", "ನಿದ್ದೆ ಬರುತ್ತಿಲ್ಲ", "தூக்கம் வரவில்லை"),
        listOf("turn on do not disturb", "brightness down"),
    ),
    Lonely(
        listOf("lonely", "alone", "bored", "akela", "akeli", "अकेला", "अकेली", "अकेलापन", "बोर", "ఒంటరిగా", "ఒంటరి", "బోర్", "ಒಂಟಿ", "ಬೇಸರ", "தனிமை", "தனியாக", "போர்"),
        listOf("call my family"),
    ),
    Heat(
        listOf("very hot", "so hot", "too hot", "thirsty", "bahut garmi", "garmi", "बहुत गर्मी", "प्यास", "చాలా వేడి", "దాహం", "ತುಂಬಾ ಸೆಖೆ", "ಬಾಯಾರಿಕೆ", "ரொம்ப வெயில்", "தாகம்"),
        listOf("remind me every 2 hours to drink water"),
    ),
    Out(
        listOf("going out", "going to the market", "going for a walk", "bahar ja", "बाहर जा", "बाजार जा", "टहलने जा", "బయటకు వెళ్తున్నా", "మార్కెట్‌కు వెళ్తున్నా", "ಹೊರಗೆ ಹೋಗುತ್ತಿದ್ದೇನೆ", "வெளியே போகிறேன்"),
        listOf("remind me in 2 hours to check my medicines"),
    );

    companion object {
        private val yes = setOf("yes", "yeah", "yep", "sure", "ok", "okay", "please", "go ahead", "do it", "haan", "han", "ha", "हाँ", "हां", "ठीक", "जी", "कर दो", "అవును", "సరే", "చేయి", "ಹೌದು", "ಸರಿ", "ಮಾಡು", "ஆமாம்", "சரி", "செய்")
        private val no = setOf("no", "nope", "not now", "don't", "nahi", "na", "नहीं", "मत", "వద్దు", "లేదు", "ಬೇಡ", "ಇಲ್ಲ", "வேண்டாம்", "இல்லை")

        private fun tokens(s: String) = s.lowercase().split(Regex("[^\\p{L}\\p{M}']+")).filter { it.isNotEmpty() }

        fun detect(text: String): Offer? {
            val s = text.lowercase()
            if (s.contains("?")) return null
            return entries.firstOrNull { o -> o.words.any { s.contains(it) } }
        }

        fun answer(text: String): Boolean? {
            val s = text.lowercase().trim()
            val t = tokens(s)
            if (t.size > 6) return null
            if (no.any { if (it.contains(' ')) s.contains(it) else it in t }) return false
            if (yes.any { if (it.contains(' ')) s.contains(it) else it in t }) return true
            return null
        }
    }
}
