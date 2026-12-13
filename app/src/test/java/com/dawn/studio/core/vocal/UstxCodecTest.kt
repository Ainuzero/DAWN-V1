package com.dawn.studio.core.vocal

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.VocalNote
import org.junit.Assert.*
import org.junit.Test

class UstxCodecTest {

    @Test
    fun exportAndParseUstx_preservesNotesAndLyrics() {
        val notes = listOf(
            VocalNote(
                midiNote = MidiNote("v1", 60, 0, 480, 100),
                lyricSyllable = "do",
                phonemeSequence = listOf("d", "o")
            ),
            VocalNote(
                midiNote = MidiNote("v2", 62, 480, 480, 100),
                lyricSyllable = "re",
                phonemeSequence = listOf("r", "e")
            )
        )

        val ustxString = UstxCodec.exportToUstx(
            projectTitle = "Test Song",
            bpm = 120.0,
            singer = "Dawn Singer",
            vocalNotes = notes
        )

        assertTrue(ustxString.contains("name: \"Test Song\""))
        assertTrue(ustxString.contains("tone: 60"))
        assertTrue(ustxString.contains("lyric: \"do\""))

        val parsedNotes = UstxCodec.parseUstx(ustxString)
        assertEquals(2, parsedNotes.size)
        assertEquals(60, parsedNotes[0].midiNote.pitch)
        assertEquals("do", parsedNotes[0].lyricSyllable)
        assertEquals(62, parsedNotes[1].midiNote.pitch)
        assertEquals("re", parsedNotes[1].lyricSyllable)
    }
}
