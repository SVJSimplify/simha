package com.simha.app.llm

object HealthMemory {
    val kinds = setOf("condition", "medicine", "allergy")

    private val dangling = setOf("of", "to", "from", "for", "with", "by", "on", "in")
    private val lead = Regex(
        "^(?:i (?:have|got|am|'m)\\s+)?(?:an?\\s+|my\\s+|some\\s+)?(?:(?:allergic|allergy|allergies|sensitive)\\s+(?:of|to|from|for)\\s+|allergic\\s+)",
        RegexOption.IGNORE_CASE,
    )
    private val tail = Regex("\\s+(?:allergy|allergies)$", RegexOption.IGNORE_CASE)

    fun split(s: String): List<String> = s.split(',', ';', '\n').map { it.trim() }.filter { it.isNotEmpty() && it.lowercase() !in dangling }

    fun clean(s: String): String = s.trim().replace(lead, "").replace(tail, "").trim().trimEnd('.', '!', '?').trim()

    private fun norm(s: String) = s.lowercase().replace(Regex("\\s+"), " ").trim()

    fun merge(existing: String, add: String): Pair<String, Boolean> {
        val items = split(existing).toMutableList()
        val seen = items.map(::norm).toMutableSet()
        var changed = false
        for (raw in split(add.replace(" and ", ", ", ignoreCase = true))) {
            val a = clean(raw)
            if (a.length < 2 || a.lowercase() in dangling) continue
            if (seen.add(norm(a))) {
                items += a
                changed = true
            }
        }
        return items.joinToString(", ") to changed
    }
}
