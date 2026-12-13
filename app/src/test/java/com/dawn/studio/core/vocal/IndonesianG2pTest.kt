package com.dawn.studio.core.vocal

import org.junit.Assert.*
import org.junit.Test

class IndonesianG2pTest {

    @Test
    fun convertWordToPhonemes_handlesDigraphsAndVowels() {
        val phonemes = IndonesianG2p.convertWordToPhonemes("bintang")
        assertTrue(phonemes.contains("ng"))
        assertEquals(listOf("b", "i", "n", "t", "a", "ng"), phonemes)
    }

    @Test
    fun syllabify_splitsCommonIndonesianWords() {
        val syllables = IndonesianG2p.syllabify("saya suka bernyanyi")
        assertTrue(syllables.isNotEmpty())
        assertTrue(syllables.contains("sa"))
        assertTrue(syllables.contains("ya"))
    }
}
