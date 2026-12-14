package com.dawnv1.studio.core.midi

import com.dawnv1.studio.core.plan.PlanCompiler
import java.io.ByteArrayOutputStream

/**
 * Penulis Standard MIDI File (SMF) Type 1 minimal:
 * track tempo/meta + satu track per compiled track. Cukup untuk ekspor MVP dan unit test;
 * tidak menangkap semua meta-event/controller pada fase ini.
 */
object SmfWriter {

    private const val MTHD = "MThd"
    private const val MTRK = "MTrk"

    fun render(tracks: List<PlanCompiler.CompiledTrack>, bpm: Int, ppq: Long = 480L): ByteArray {
        val out = ByteArrayOutputStream()

        // Header
        out.write(MTHD.toByteArray(Charsets.US_ASCII))
        out.writeBe32(6)
        out.writeBe16(1)                                  // format 1
        out.writeBe16(tracks.size + 1)                   // meta track + data tracks
        out.writeBe16(ppq.toInt())

        // Track 0: tempo + time signature + EOT
        val meta = ByteArrayOutputStream()
        val usPerQuarter = (60_000_000.0 / bpm.coerceIn(20, 320)).toInt()
        meta.write(0xFF); meta.write(0x51); meta.write(0x03)
        meta.writeByte((usPerQuarter shr 16) and 0xFF)
        meta.writeByte((usPerQuarter shr 8) and 0xFF)
        meta.writeByte(usPerQuarter and 0xFF)
        meta.write(0xFF); meta.write(0x58); meta.write(0x04)
        meta.write(4); meta.write(2); meta.write(24); meta.write(8)
        meta.write(0xFF); meta.write(0x2F); meta.write(0x00); meta.write(0x00)
        out.writeTrack(MTRK, meta.toByteArray())

        tracks.forEach { track ->
            val events = mutableListOf<Pair<Long, ByteArray>>()
            events += 0L to byteArrayOf(0xC0 or (track.channel and 0x0F), track.program.toByte())
            track.notes.forEach { note ->
                val on = byteArrayOf(
                    (0x90 or (note.channel and 0x0F)).toByte(),
                    note.pitch.toByte(),
                    note.velocity.toByte(),
                )
                val off = byteArrayOf(
                    (0x80 or (note.channel and 0x0F)).toByte(),
                    note.pitch.toByte(),
                    0x00,
                )
                events += note.startTick to on
                events += note.startTick + note.durationTicks to off
            }
            events.sortWith(compareBy({ it.first }, { ev -> ev.second[0].toInt() and 0xFF }))

            val body = ByteArrayOutputStream()
            var lastTick = 0L
            events.forEach { (tick, bytes) ->
                body.writeVlq(tick - lastTick)
                body.write(bytes)
                lastTick = tick
            }
            body.write(0xFF); body.write(0x2F); body.write(0x00); body.write(0x00)
            out.writeTrack(MTRK, body.toByteArray())
        }

        return out.toByteArray()
    }

    private fun ByteArrayOutputStream.writeTrack(id: String, body: ByteArray) {
        write(id.toByteArray(Charsets.US_ASCII))
        writeBe32(body.size)
        write(body)
    }

    private fun ByteArrayOutputStream.writeBe16(v: Int) {
        write((v shr 8) and 0xFF); write(v and 0xFF)
    }

    private fun ByteArrayOutputStream.writeBe32(v: Int) {
        write((v shr 24) and 0xFF); write((v shr 16) and 0xFF)
        write((v shr 8) and 0xFF); write(v and 0xFF)
    }

    /** MIDI variable-length quantity. */
    private fun ByteArrayOutputStream.writeVlq(value: Long) {
        var v = value
        val buffer = arrayListOf<Byte>()
        buffer.add((v and 0x7F).toByte())
        v = v shr 7
        while (v > 0) {
            buffer.add(((v and 0x7F) or 0x80).toByte())
            v = v shr 7
        }
        buffer.reversed().forEach { write(it.toInt()) }
    }
}
