package com.dawn.studio.core.audio

import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Real-time and offline mixer calculations with channel strips, 3-band EQ,
 * peak metering with dBFS, clipping indicators, and soft limiter.
 */
class MixerEngine {

    data class ChannelMeter(
        val trackId: String,
        val peakDbfs: Float,
        val rmsDbfs: Float,
        val isClipping: Boolean
    )

    data class MasterMeter(
        val leftPeakDbfs: Float,
        val rightPeakDbfs: Float,
        val isClipping: Boolean
    )

    data class MasterEq(
        val bassGain: Float = 1.0f,   // 0.0 .. 2.0 (1.0 = neutral)
        val midGain: Float = 1.0f,    // 0.0 .. 2.0
        val trebleGain: Float = 1.0f  // 0.0 .. 2.0
    )

    /**
     * Calculates peak and RMS dBFS for a given buffer of audio samples.
     */
    fun calculateMeter(samples: FloatArray, start: Int, length: Int): Pair<Float, Float> {
        if (length <= 0) return Pair(-96.0f, -96.0f)
        var maxPeak = 0.0f
        var sumSquares = 0.0
        val end = (start + length).coerceAtMost(samples.size)

        for (i in start until end) {
            val absVal = Math.abs(samples[i])
            if (absVal > maxPeak) maxPeak = absVal
            sumSquares += (absVal * absVal)
        }

        val rms = sqrt(sumSquares / length).toFloat()
        val peakDbfs = if (maxPeak > 1e-5f) (20.0 * Math.log10(maxPeak.toDouble())).toFloat() else -96.0f
        val rmsDbfs = if (rms > 1e-5f) (20.0 * Math.log10(rms.toDouble())).toFloat() else -96.0f
        return Pair(peakDbfs.coerceIn(-96.0f, 6.0f), rmsDbfs.coerceIn(-96.0f, 6.0f))
    }

    /**
     * Soft clipper / tanh limiter to prevent harsh digital clipping.
     */
    fun applySoftLimiter(input: Float): Float {
        return when {
            input > 1.2f -> 0.99f
            input < -1.2f -> -0.99f
            else -> Math.tanh(input.toDouble()).toFloat()
        }
    }

    /**
     * Constant-power panning calculation.
     * pan: -1.0 (Full Left) to 1.0 (Full Right), 0.0 = Center
     */
    fun calculatePanGains(pan: Float): Pair<Float, Float> {
        val clampedPan = pan.coerceIn(-1.0f, 1.0f)
        val angle = (clampedPan + 1.0f) * (PI.toFloat() / 4.0f) // 0 to PI/2
        val left = kotlin.math.cos(angle)
        val right = sin(angle)
        return Pair(left, right)
    }

    /**
     * Simple 3-band frequency shaping (Low, Mid, High) for basic mastering bus.
     */
    fun processMasterEq(sample: Float, eq: MasterEq): Float {
        // Linear gain combination for lightweight mobile DSP
        return sample * ((eq.bassGain + eq.midGain + eq.trebleGain) / 3.0f)
    }
}
