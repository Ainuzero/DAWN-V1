package com.dawn.studio.core.midi

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/**
 * Standard MIDI File (SMF Format 1) encoder and decoder for [Track] lists.
 */
object SmfCodec {

    const val DEFAULT_PPQN = 480

    private data class MidiEvent(
        val tick: Long,
        val order: Int, // 0 = Note Off, 1 = Note On (so Note Off precedes Note On at same tick)
        val status: Int,
        val data1: Int,
        val data2: Int
    )

    fun encode(
        tracks: List<Track>,
        bpm: Double = 120.0,
        ppqn: Int = DEFAULT_PPQN
    ): ByteArray {
        require(ppqn in 1..32767) { "PPQN must be 1..32767" }
        require(bpm > 0.0) { "BPM must be > 0" }

        val out = ByteArrayOutputStream()
        val totalTracks = tracks.size + 1 // Track 0 = conductor/tempo track

        // Header chunk: MThd
        out.write("MThd".toByteArray(Charsets.US_ASCII))
        out.writeInt32(6)
        out.writeInt16(1) // Format 1
        out.writeInt16(totalTracks)
        out.writeInt16(ppqn)

        // Conductor track (Track 0)
        out.writeChunk("MTrk", buildConductorTrack(bpm))

        // Music tracks
        tracks.forEach { track ->
            out.writeChunk("MTrk", buildMusicTrack(track))
        }

        return out.toByteArray()
    }

    fun decode(bytes: ByteArray): List<Track> {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        require(bytes.size >= 14) { "Invalid SMF: too short" }

        val headerTag = ByteArray(4).also { buf.get(it) }.toString(Charsets.US_ASCII)
        require(headerTag == "MThd") { "Invalid SMF header: $headerTag" }
        val headerLen = buf.int
        require(headerLen >= 6) { "Invalid SMF header length: $headerLen" }

        buf.short // format
        val numTracks = buf.short.toInt() and 0xFFFF
        buf.short // ppqn
        if (headerLen > 6) {
            buf.position(buf.position() + (headerLen - 6))
        }

        val result = mutableListOf<Track>()
        for (trackIndex in 0 until numTracks) {
            if (buf.remaining() < 8) break
            val chunkTag = ByteArray(4).also { buf.get(it) }.toString(Charsets.US_ASCII)
            val chunkLen = buf.int
            require(chunkLen >= 0 && buf.remaining() >= chunkLen) {
                "Invalid MTrk chunk length: $chunkLen"
            }
            val chunkBytes = ByteArray(chunkLen).also { buf.get(it) }
            if (chunkTag == "MTrk") {
                val parsed = parseTrackChunk(chunkBytes, trackIndex)
                if (parsed.midiNotes.isNotEmpty()) {
                    result.add(parsed)
                }
            }
        }
        return result
    }

    private fun buildConductorTrack(bpm: Double): ByteArray {
        val track = ByteArrayOutputStream()
        val microsecondsPerQuarter = (60_000_000.0 / bpm).roundToInt().coerceIn(1, 0xFFFFFF)

        // Delta 0, Set Tempo (FF 51 03 tt tt tt)
        track.writeVlq(0)
        track.write(0xFF)
        track.write(0x51)
        track.write(0x03)
        track.write((microsecondsPerQuarter shr 16) and 0xFF)
        track.write((microsecondsPerQuarter shr 8) and 0xFF)
        track.write(microsecondsPerQuarter and 0xFF)

        // End of Track (FF 2F 00)
        track.writeVlq(0)
        track.write(0xFF)
        track.write(0x2F)
        track.write(0x00)
        return track.toByteArray()
    }

    private fun buildMusicTrack(track: Track): ByteArray {
        val out = ByteArrayOutputStream()

        // Track Name meta-event (FF 03 len bytes)
        val nameBytes = track.name.toByteArray(Charsets.UTF_8)
        out.writeVlq(0)
        out.write(0xFF)
        out.write(0x03)
        out.writeVlq(nameBytes.size.toLong())
        out.write(nameBytes)

        val events = mutableListOf<MidiEvent>()
        val allNotes = track.midiNotes + track.vocalNotes.map { it.midiNote }
        for (note in allNotes) {
            val ch = note.channel.coerceIn(0, 15)
            events.add(
                MidiEvent(
                    tick = note.startTick.coerceAtLeast(0L),
                    order = 1,
                    status = 0x90 or ch,
                    data1 = note.pitch,
                    data2 = note.velocity
                )
            )
            events.add(
                MidiEvent(
                    tick = (note.startTick + note.durationTicks).coerceAtLeast(0L),
                    order = 0,
                    status = 0x80 or ch,
                    data1 = note.pitch,
                    data2 = 0
                )
            )
        }

        events.sortWith(compareBy<MidiEvent> { it.tick }.thenBy { it.order }.thenBy { it.data1 })

        var lastTick = 0L
        for (ev in events) {
            val delta = (ev.tick - lastTick).coerceAtLeast(0L)
            lastTick = ev.tick
            out.writeVlq(delta)
            out.write(ev.status)
            out.write(ev.data1)
            out.write(ev.data2)
        }

        // End of Track
        out.writeVlq(0)
        out.write(0xFF)
        out.write(0x2F)
        out.write(0x00)

        return out.toByteArray()
    }

    private fun parseTrackChunk(chunkBytes: ByteArray, trackIndex: Int): Track {
        var pos = 0
        var currentTick = 0L
        var runningStatus = 0
        var trackName = "Track $trackIndex"

        data class ActiveNote(val startTick: Long, val velocity: Int)
        val activeNotes = mutableMapOf<Int, ArrayDeque<ActiveNote>>()
        val completedNotes = mutableListOf<MidiNote>()
        var noteCounter = 0

        fun readByte(): Int = chunkBytes[pos++].toInt() and 0xFF

        fun readVlq(): Long {
            var value = 0L
            while (pos < chunkBytes.size) {
                val b = readByte()
                value = (value shl 7) or (b and 0x7F).toLong()
                if ((b and 0x80) == 0) break
            }
            return value
        }

        while (pos < chunkBytes.size) {
            val delta = readVlq()
            currentTick += delta
            if (pos >= chunkBytes.size) break

            val peek = chunkBytes[pos].toInt() and 0xFF
            val status: Int
            if (peek >= 0x80) {
                status = readByte()
                if (status < 0xF0) {
                    runningStatus = status
                }
            } else {
                status = runningStatus
            }

            when {
                status == 0xFF -> {
                    if (pos >= chunkBytes.size) break
                    val metaType = readByte()
                    val len = readVlq().toInt()
                    val end = (pos + len).coerceAtMost(chunkBytes.size)
                    if (metaType == 0x03 && len > 0) {
                        trackName = String(chunkBytes, pos, end - pos, Charsets.UTF_8)
                    }
                    pos = end
                    if (metaType == 0x2F) break
                }
                status == 0xF0 || status == 0xF7 -> {
                    val len = readVlq().toInt()
                    pos = (pos + len).coerceAtMost(chunkBytes.size)
                }
                (status and 0xF0) == 0x90 -> {
                    val pitch = readByte() and 0x7F
                    val velocity = readByte() and 0x7F
                    val channel = status and 0x0F
                    val key = (channel shl 8) or pitch
                    if (velocity > 0) {
                        activeNotes.getOrPut(key) { ArrayDeque() }
                            .addLast(ActiveNote(currentTick, velocity))
                    } else {
                        val started = activeNotes[key]?.removeFirstOrNull()
                        if (started != null) {
                            val duration = (currentTick - started.startTick).coerceAtLeast(1L)
                            completedNotes.add(
                                MidiNote(
                                    noteId = "t${trackIndex}_n${noteCounter++}",
                                    pitch = pitch,
                                    startTick = started.startTick,
                                    durationTicks = duration,
                                    velocity = started.velocity,
                                    channel = channel
                                )
                            )
                        }
                    }
                }
                (status and 0xF0) == 0x80 -> {
                    val pitch = readByte() and 0x7F
                    readByte() // release velocity
                    val channel = status and 0x0F
                    val key = (channel shl 8) or pitch
                    val started = activeNotes[key]?.removeFirstOrNull()
                    if (started != null) {
                        val duration = (currentTick - started.startTick).coerceAtLeast(1L)
                        completedNotes.add(
                            MidiNote(
                                noteId = "t${trackIndex}_n${noteCounter++}",
                                pitch = pitch,
                                startTick = started.startTick,
                                durationTicks = duration,
                                velocity = started.velocity,
                                channel = channel
                            )
                        )
                    }
                }
                (status and 0xF0) in listOf(0xC0, 0xD0) -> {
                    if (pos < chunkBytes.size) pos++
                }
                else -> {
                    // 2-byte channel voice messages (0xA0, 0xB0, 0xE0)
                    pos = (pos + 2).coerceAtMost(chunkBytes.size)
                }
            }
        }

        completedNotes.sortWith(compareBy<MidiNote> { it.startTick }.thenBy { it.pitch })
        return Track(
            id = "smf_track_$trackIndex",
            name = trackName,
            type = TrackType.MIDI,
            midiNotes = completedNotes
        )
    }

    private fun ByteArrayOutputStream.writeChunk(tag: String, data: ByteArray) {
        write(tag.toByteArray(Charsets.US_ASCII))
        writeInt32(data.size)
        write(data)
    }

    private fun ByteArrayOutputStream.writeInt32(value: Int) {
        write((value ushr 24) and 0xFF)
        write((value ushr 16) and 0xFF)
        write((value ushr 8) and 0xFF)
        write(value and 0xFF)
    }

    private fun ByteArrayOutputStream.writeInt16(value: Int) {
        write((value ushr 8) and 0xFF)
        write(value and 0xFF)
    }

    private fun ByteArrayOutputStream.writeVlq(value: Long) {
        var v = value.coerceAtLeast(0L)
        val buffer = IntArray(5)
        var count = 0
        buffer[count++] = (v and 0x7F).toInt()
        v = v ushr 7
        while (v > 0) {
            buffer[count++] = ((v and 0x7F).toInt()) or 0x80
            v = v ushr 7
        }
        for (i in count - 1 downTo 0) {
            write(buffer[i])
        }
    }
}
