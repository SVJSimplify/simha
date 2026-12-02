package com.simha.app.care

import com.simha.app.intent.Lex

sealed interface StockCmd {
    val name: String?

    data class Have(override val name: String?, val count: Int, val guessedPack: Boolean = false) : StockCmd
    data class Delta(override val name: String?, val delta: Int, val took: Boolean = false) : StockCmd
    data class Bought(override val name: String?) : StockCmd
}

object Counts {
    const val MAX = 9999
    const val DEFAULT_STRIP = 10

    private val words: Map<String, Int> = buildMap {
        listOf("zero", "शून्य", "సున్నా", "ಸೊನ್ನೆ", "பூஜ்யம்").forEach { put(it, 0) }
        val en = listOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen", "twenty")
        en.forEachIndexed { i, w -> put(w, i + 1) }
        mapOf("thirty" to 30, "forty" to 40, "fifty" to 50, "sixty" to 60, "seventy" to 70, "eighty" to 80, "ninety" to 90, "hundred" to 100).forEach { (k, v) -> put(k, v) }
        val hi = listOf(
            "एक", "दो", "तीन", "चार", "पांच", "छह", "सात", "आठ", "नौ", "दस", "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस", "बीस",
            "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस", "तीस",
            "इकतीस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस", "चालीस",
            "इकतालीस", "बयालीस", "तैंतालीस", "चौवालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उनचास", "पचास",
        )
        hi.forEachIndexed { i, w -> put(w, i + 1) }
        put("पाँच", 5); put("पन्द्रह", 15); put("छः", 6); put("अठाईस", 28)
        mapOf("साठ" to 60, "सत्तर" to 70, "अस्सी" to 80, "नब्बे" to 90, "सौ" to 100).forEach { (k, v) -> put(k, v) }
        val te = listOf(
            "ఒకటి", "రెండు", "మూడు", "నాలుగు", "ఐదు", "ఆరు", "ఏడు", "ఎనిమిది", "తొమ్మిది", "పది", "పదకొండు", "పన్నెండు", "పదమూడు", "పద్నాలుగు", "పదిహేను", "పదహారు", "పదిహేడు", "పద్దెనిమిది", "పంతొమ్మిది", "ఇరవై",
        )
        te.forEachIndexed { i, w -> put(w, i + 1) }
        mapOf("ముప్పై" to 30, "నలభై" to 40, "యాభై" to 50, "అరవై" to 60, "డెబ్బై" to 70, "ఎనభై" to 80, "తొంభై" to 90, "వంద" to 100).forEach { (k, v) -> put(k, v) }
        val kn = listOf(
            "ಒಂದು", "ಎರಡು", "ಮೂರು", "ನಾಲ್ಕು", "ಐದು", "ಆರು", "ಏಳು", "ಎಂಟು", "ಒಂಬತ್ತು", "ಹತ್ತು", "ಹನ್ನೊಂದು", "ಹನ್ನೆರಡು", "ಹದಿಮೂರು", "ಹದಿನಾಲ್ಕು", "ಹದಿನೈದು", "ಹದಿನಾರು", "ಹದಿನೇಳು", "ಹದಿನೆಂಟು", "ಹತ್ತೊಂಬತ್ತು", "ಇಪ್ಪತ್ತು",
        )
        kn.forEachIndexed { i, w -> put(w, i + 1) }
        mapOf("ಮೂವತ್ತು" to 30, "ನಲವತ್ತು" to 40, "ಐವತ್ತು" to 50, "ಅರವತ್ತು" to 60, "ಎಪ್ಪತ್ತು" to 70, "ಎಂಭತ್ತು" to 80, "ತೊಂಬತ್ತು" to 90, "ನೂರು" to 100).forEach { (k, v) -> put(k, v) }
        val ta = listOf(
            "ஒன்று", "இரண்டு", "மூன்று", "நான்கு", "ஐந்து", "ஆறு", "ஏழு", "எட்டு", "ஒன்பது", "பத்து", "பதினொன்று", "பன்னிரண்டு", "பதின்மூன்று", "பதினான்கு", "பதினைந்து", "பதினாறு", "பதினேழு", "பதினெட்டு", "பத்தொன்பது", "இருபது",
        )
        ta.forEachIndexed { i, w -> put(w, i + 1) }
        mapOf("முப்பது" to 30, "நாற்பது" to 40, "ஐம்பது" to 50, "அறுபது" to 60, "எழுபது" to 70, "எண்பது" to 80, "தொண்ணூறு" to 90, "நூறு" to 100).forEach { (k, v) -> put(k, v) }
        fused(this)
    }

    private fun fused(out: MutableMap<String, Int>) {
        val teTens = listOf("ఇరవై" to 20, "ముప్పై" to 30, "నలభై" to 40, "యాభై" to 50, "అరవై" to 60, "డెబ్బై" to 70, "ఎనభై" to 80, "తొంభై" to 90)
        val teUnits = listOf("ఒకటి", "రెండు", "మూడు", "నాలుగు", "ఐదు", "ఆరు", "ఏడు", "ఎనిమిది", "తొమ్మిది")
        teTens.forEach { (t, v) -> teUnits.forEachIndexed { i, u -> out.putIfAbsent(t + u, v + i + 1) } }
        val knSign = mapOf('ಅ' to "", 'ಆ' to "ಾ", 'ಇ' to "ಿ", 'ಉ' to "ು", 'ಎ' to "ೆ", 'ಏ' to "ೇ", 'ಐ' to "ೈ", 'ಒ' to "ೊ", 'ಓ' to "ೋ")
        val knTens = listOf("ಇಪ್ಪತ್ತು" to 20, "ಮೂವತ್ತು" to 30, "ನಲವತ್ತು" to 40, "ಐವತ್ತು" to 50, "ಅರವತ್ತು" to 60, "ಎಪ್ಪತ್ತು" to 70, "ಎಂಭತ್ತು" to 80, "ತೊಂಬತ್ತು" to 90)
        val knUnits = listOf("ಒಂದು", "ಎರಡು", "ಮೂರು", "ನಾಲ್ಕು", "ಐದು", "ಆರು", "ಏಳು", "ಎಂಟು", "ಒಂಬತ್ತು")
        knTens.forEach { (t, v) ->
            knUnits.forEachIndexed { i, u ->
                val n = v + i + 1
                val sign = knSign[u.first()]
                if (sign != null) out.putIfAbsent(t.dropLast(1) + sign + u.drop(1), n)
                else {
                    out.putIfAbsent(t.dropLast(1) + u, n)
                    out.putIfAbsent(t.dropLast(2) + u, n)
                }
            }
        }
        val taSign = mapOf('அ' to "", 'ஆ' to "ா", 'இ' to "ி", 'ஈ' to "ீ", 'உ' to "ு", 'எ' to "ெ", 'ஏ' to "ே", 'ஐ' to "ை", 'ஒ' to "ொ", 'ஓ' to "ோ")
        val taTens = listOf("இருபது" to 20, "முப்பது" to 30, "நாற்பது" to 40, "ஐம்பது" to 50, "அறுபது" to 60, "எழுபது" to 70, "எண்பது" to 80, "தொண்ணூறு" to 90)
        val taUnits = listOf("ஒன்று", "இரண்டு", "மூன்று", "நான்கு", "ஐந்து", "ஆறு", "ஏழு", "எட்டு", "ஒன்பது")
        taTens.forEach { (t, v) ->
            val stem = t.dropLast(1)
            val cons = stem.last()
            taUnits.forEachIndexed { i, u ->
                val n = v + i + 1
                val sign = taSign[u.first()]
                if (sign != null) out.putIfAbsent(stem + "்" + cons + sign + u.drop(1), n)
                else out.putIfAbsent(stem + "்" + cons + "ி" + u, n)
            }
        }
    }

    private val token = Regex("[\\p{L}\\p{M}\\p{N}]+")
    private val zw = Regex("[​‌‍⁠]")

    private val unitWords = "tablets?|tabs?|capsules?|caps?|pills?|goli|golis|गोली\\S*|गोलि\\S*|टैबलेट\\S*|कैप्सूल\\S*|మాత్ర\\S*|ಮಾತ್ರೆ\\S*|மாத்திரை\\S*|கேப்சூல்\\S*|கேப்ஸ்யூல்\\S*|టాబ్లెట్\\S*|ಟ್ಯಾಬ್ಲೆಟ್\\S*|டேப்லெட்\\S*"
    private val stripWords = "strips?|sheets?|packs?|packets?|पत्ते|पत्ता|पत्ती|पैकेट\\S*|स्ट्रिप\\S*|ప్యాక్\\S*|స్ట్రిప్\\S*|ಸ್ಟ್ರಿಪ್\\S*|ಪ್ಯಾಕ್\\S*|ஸ்ட்ரிப்\\S*|பேக்\\S*|அட்டை\\S*|అట్ట\\S*"
    private val unitRe = Regex("(\\d{1,4})\\s*(?:$unitWords)")
    private val stripRe = Regex("(\\d{1,3})\\s*(?:$stripWords)(?:\\s*(?:of|each|containing|having|with|के|की|वाले|वाला|ఒక్కొక్క\\S*|ప్రతి|ಪ್ರತಿ|ಒಂದರಲ್ಲಿ|ஒவ்வொன்றிலும்|ஒவ்வொரு)?\\s*(\\d{1,3})(?!\\d))?")
    private val timesRe = Regex("(\\d{1,3})\\s*[x×]\\s*(\\d{1,3})")
    private val numRe = Regex("(?<![\\d:.])(\\d{1,4})(?![\\d:.])")

    private val have = listOf(
        "have", "got", "left", "remaining", "remain", "stock", "है", "हैं", "बचे", "बची", "बचा", "बाकी", "पास",
        "ఉన్నాయి", "ఉన్నాయ్", "మిగిలాయి", "మిగిలి", "ఉంది", "ಇವೆ", "ಇದೆ", "ಉಳಿದಿವೆ", "ಉಳಿದಿ", "ಬಾಕಿ", "இருக்கு", "இருக்கிறது", "இருக்கின்றன", "மீதம்", "உள்ளன", "உள்ளது",
    )
    private val bought = listOf(
        "bought", "purchased", "purchase", "got more", "refilled", "restocked", "picked up", "kharida", "khareeda", "खरीद", "खरीदी", "खरीदा", "लाया", "लाई", "ले आया", "ले आई",
        "కొన్నాను", "కొన్నా", "కొన్నాం", "కొనుక్కున్నా", "కొనుక్కున్నాను", "తెచ్చాను", "తెచ్చా", "ಖರೀದಿ", "ಖರೀದಿಸಿದೆ", "ತಂದೆ", "ತಂದಿದ್ದೇನೆ", "ಕೊಂಡೆ", "வாங்கி", "வாங்கினேன்", "வாங்கிட்டேன்", "வாங்கிவந்தேன்",
    )
    private val lost = listOf(
        "lost", "lose", "dropped", "spilled", "misplaced", "threw", "thrown", "wasted", "broke", "broken", "gave away", "thrown away",
        "खो", "खोई", "खोया", "खोईं", "गिर", "गिरा", "गुम", "फेंक", "फेंकी",
        "పోగొట్టుకున్నా", "పోగొట్టుకున్నాను", "పోయాయి", "పడిపోయాయి", "పారేశా", "పారేశాను", "ಕಳೆದುಕೊಂಡೆ", "ಕಳೆದು", "ಬಿದ್ದು", "ಚೆಲ್ಲಿ", "ಚೆಲ್ಲಿದೆ", "தொலைத்", "தொலைந்", "கொட்டி", "விழுந்",
    )
    private val tookExtra = listOf("used", "consumed", "ate", "swallowed", "खाई", "खाईं", "ली", "ಕುಡಿದೆ", "குடித்தேன்")
    private val tookWords = Lex.took + tookExtra
    private val asciiCache = java.util.concurrent.ConcurrentHashMap<String, Regex>()

    fun digits(raw: String): String {
        val sb = StringBuilder()
        raw.lowercase().replace(zw, "").forEach { ch ->
            val c = ch.code
            sb.append(
                when (c) {
                    in 0x0966..0x096F -> '0' + (c - 0x0966)
                    in 0x0C66..0x0C6F -> '0' + (c - 0x0C66)
                    in 0x0CE6..0x0CEF -> '0' + (c - 0x0CE6)
                    in 0x0BE6..0x0BEF -> '0' + (c - 0x0BE6)
                    else -> ch
                }
            )
        }
        return sb.toString().replace("’", "'")
    }

    fun numberize(s: String): String {
        val ms = token.findAll(s).toList()
        if (ms.isEmpty()) return s
        class Piece(val start: Int, var end: Int, var text: String, var num: Int?, val fromWord: Boolean)
        val pieces = ArrayList<Piece>()
        for (m in ms) {
            val w = m.value
            val v = words[w]
            val prev = pieces.lastOrNull()
            val gap = if (prev != null) s.substring(prev.end, m.range.first) else ""
            if (v != null) {
                val pn = prev?.num
                if (prev != null && pn != null && prev.fromWord && gap.isBlank()) {
                    if (pn in 20..90 && pn % 10 == 0 && v in 1..9) {
                        prev.num = pn + v; prev.text = (pn + v).toString(); prev.end = m.range.last + 1
                        continue
                    }
                    if (v == 100 && pn in 1..9) {
                        prev.num = pn * 100; prev.text = (pn * 100).toString(); prev.end = m.range.last + 1
                        continue
                    }
                }
                pieces += Piece(m.range.first, m.range.last + 1, v.toString(), v, true)
            } else pieces += Piece(m.range.first, m.range.last + 1, w, null, false)
        }
        val sb = StringBuilder()
        var pos = 0
        for (p in pieces) {
            sb.append(s, pos, p.start).append(p.text)
            pos = p.end
        }
        sb.append(s, pos, s.length)
        return sb.toString()
    }

    fun clean(raw: String): String = numberize(digits(raw)).trim().trimEnd('.', '!', '।', ',').trim()

    private fun hit(t: String, w: String): Boolean = when {
        w.all { it.code < 0x80 } -> asciiCache.getOrPut(w) { Regex("(?<![a-z0-9])" + Regex.escape(w) + "(?![a-z0-9])") }.containsMatchIn(t)
        w.length <= 3 -> token.findAll(t).any { it.value == w }
        else -> t.contains(w)
    }

    private fun has(t: String, l: List<String>): Boolean = l.any { hit(t, it) }

    private fun units(t: String): Boolean = Regex("(?<![a-z0-9])(?:$unitWords)").containsMatchIn(t)

    fun matchName(t0: String, names: List<String>): String? {
        val t = t0.lowercase()
        names.filter { it.isNotBlank() && t.contains(it.trim().lowercase()) }.maxByOrNull { it.length }?.let { return it }
        return names.firstOrNull { n ->
            val f = n.trim().lowercase().split(' ', '-').firstOrNull().orEmpty()
            f.length >= 4 && token.findAll(t).any { it.value.length >= 4 && (it.value.startsWith(f.take(4)) || f.startsWith(it.value.take(4))) }
        }
    }

    fun count(t: String, allowBare: Boolean): Pair<Int, Boolean>? {
        stripRe.find(t)?.let { m ->
            val n = m.groupValues[1].toInt()
            val per = m.groupValues[2].toIntOrNull()
            if (per != null && per > 0) return (n * per).coerceAtMost(MAX) to false
            val u = unitRe.find(t)
            if (u != null) return u.groupValues[1].toInt() to false
            if (n > 0) return (n * DEFAULT_STRIP).coerceAtMost(MAX) to true
        }
        timesRe.find(t)?.let { m -> return (m.groupValues[1].toInt() * m.groupValues[2].toInt()).coerceAtMost(MAX) to false }
        unitRe.find(t)?.let { return it.groupValues[1].toInt() to false }
        if (allowBare) numRe.find(t)?.let { return it.groupValues[1].toInt() to false }
        return null
    }

    fun unitCount(t: String): Int? = unitRe.find(t)?.groupValues?.get(1)?.toIntOrNull()

    fun number(raw: String): Int? {
        val t = clean(raw)
        if (t.isEmpty()) return null
        if (Regex("(?<![a-z])(none|nothing|no tablets|no pills)(?![a-z])").containsMatchIn(t)) return 0
        return count(t, true)?.first
    }

    fun parse(raw: String, names: List<String>): StockCmd? {
        if (raw.contains('?')) return null
        val t = clean(raw)
        if (t.isEmpty()) return null
        val name = matchName(t, names)
        val words = token.findAll(t).count()
        val c = count(t, true)
        val unit = units(t) || stripRe.containsMatchIn(t)
        return when {
            has(t, lost) && c != null && (name != null || unit || words <= 5) -> StockCmd.Delta(name, -c.first)
            has(t, bought) && (name != null || unit || has(t, Lex.medicine)) ->
                if (c != null && (unit || words <= 8)) StockCmd.Have(name, c.first, c.second) else StockCmd.Bought(name)
            has(t, tookWords) && c != null && (name != null || words <= 5) -> StockCmd.Delta(name, -c.first, true)
            has(t, have) && c != null && (unit || name != null) -> StockCmd.Have(name, c.first, c.second)
            else -> null
        }
    }
}
