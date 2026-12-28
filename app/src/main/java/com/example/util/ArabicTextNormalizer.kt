package com.example.util

/**
 * Normalizes Arabic text for forgiving, diacritic-insensitive search matching.
 * Strips tashkeel/diacritics and tatweel, and unifies common letter variants
 * (alef hamza forms, ta marbuta, and alef maqsura).
 */
object ArabicTextNormalizer {
    private val diacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    fun normalize(input: String): String {
        if (input.isEmpty()) return ""
        return input
            .replace(diacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .trim()
            .lowercase()
    }

    fun matches(text: String, query: String): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) return true
        return normalize(text).contains(normalizedQuery)
    }
}
