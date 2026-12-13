package com.dawn.studio.core.vocal

/**
 * Basic Indonesian Grapheme-to-Phoneme (G2P) engine and phoneme inventory.
 * Maps Indonesian orthography into standard phonetic syllables for singing synthesis.
 */
object IndonesianG2p {

    // Valid Indonesian vowel and consonant phoneme inventory
    val VOWELS = setOf("a", "i", "u", "e", "o", "schwa")
    val DIPHTHONGS = setOf("ai", "au", "oi", "ei")
    val DIGRAPHS = mapOf(
        "ng" to "ng",
        "ny" to "ny",
        "sy" to "sy",
        "kh" to "kh"
    )

    /**
     * Converts an Indonesian text/lyric line into syllable phoneme sequences.
     */
    fun convertWordToPhonemes(word: String): List<String> {
        val clean = word.lowercase().filter { it.isLetter() }
        if (clean.isEmpty()) return emptyList()

        val phonemes = mutableListOf<String>()
        var i = 0
        while (i < clean.length) {
            // Check digraphs (ng, ny, sy, kh)
            if (i + 1 < clean.length) {
                val pair = clean.substring(i, i + 2)
                if (DIGRAPHS.containsKey(pair)) {
                    phonemes.add(DIGRAPHS[pair]!!)
                    i += 2
                    continue
                }
            }
            // Check diphthongs (ai, au, oi)
            if (i + 1 < clean.length) {
                val pair = clean.substring(i, i + 2)
                if (DIPHTHONGS.contains(pair)) {
                    phonemes.add(pair)
                    i += 2
                    continue
                }
            }
            // Single character phoneme mapping
            val char = clean[i].toString()
            phonemes.add(char)
            i++
        }
        return phonemes
    }

    /**
     * Splits lyrics into syllables suitable for singing note assignment.
     */
    fun syllabify(text: String): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val syllables = mutableListOf<String>()
        for (w in words) {
            syllables.addAll(syllabifyWord(w.lowercase()))
        }
        return syllables
    }

    private fun syllabifyWord(word: String): List<String> {
        val vowels = "aiueo"
        val parts = mutableListOf<String>()
        var current = StringBuilder()

        var i = 0
        while (i < word.length) {
            current.append(word[i])
            if (vowels.contains(word[i])) {
                // If followed by single consonant and vowel, break syllable after vowel
                if (i + 2 < word.length && !vowels.contains(word[i + 1]) && vowels.contains(word[i + 2])) {
                    parts.add(current.toString())
                    current = StringBuilder()
                }
            }
            i++
        }
        if (current.isNotEmpty()) {
            if (parts.isNotEmpty() && !parts.last().any { vowels.contains(it) }) {
                parts[parts.lastIndex] = parts.last() + current.toString()
            } else {
                parts.add(current.toString())
            }
        }
        return parts
    }
}
