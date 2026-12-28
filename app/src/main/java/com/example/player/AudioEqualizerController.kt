package com.example.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import com.example.data.model.EqualizerState
import kotlin.math.abs
import kotlin.math.ln

class AudioEqualizerController {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var attachedSessionId: Int = 0
    private var hardwareAvailable: Boolean = true

    fun attachToSession(sessionId: Int, currentState: EqualizerState): Boolean {
        if (sessionId <= 0) return false
        if (attachedSessionId == sessionId && (equalizer != null || loudnessEnhancer != null)) {
            applyState(currentState)
            return hardwareAvailable
        }
        release()
        attachedSessionId = sessionId
        return try {
            val eq = runCatching {
                Equalizer(0, sessionId).apply { enabled = currentState.isEnabled }
            }.getOrNull()
            val bb = runCatching {
                BassBoost(0, sessionId).apply { enabled = currentState.isEnabled }
            }.getOrNull()
            val le = runCatching {
                LoudnessEnhancer(sessionId).apply {
                    enabled = currentState.volumeBoostPercent > 100
                }
            }.getOrNull()
            equalizer = eq
            bassBoost = bb
            loudnessEnhancer = le
            hardwareAvailable = eq != null || le != null
            applyState(currentState)
            hardwareAvailable
        } catch (_: Throwable) {
            hardwareAvailable = false
            equalizer = null
            bassBoost = null
            loudnessEnhancer = null
            false
        }
    }

    fun applyState(state: EqualizerState) {
        equalizer?.let { eq ->
            try {
                eq.enabled = state.isEnabled
                val range = eq.bandLevelRange // [minMB, maxMB] e.g. [-1500, 1500]
                val minMb = range[0].toFloat()
                val maxMb = range[1].toFloat()
                val hwBands = eq.numberOfBands.toInt()
                val virtualLogFreqs = EqualizerState.BAND_FREQUENCIES_HZ.map { ln(it.toDouble()) }

                for (hw in 0 until hwBands) {
                    val centerHz = (eq.getCenterFreq(hw.toShort()) / 1000.0).coerceAtLeast(20.0)
                    val hwLog = ln(centerHz)
                    // Interpolate smoothly from our 7-band curve
                    var weightedSum = 0.0
                    var weightTotal = 0.0
                    for (vIdx in virtualLogFreqs.indices) {
                        val dist = abs(hwLog - virtualLogFreqs[vIdx])
                        val weight = 1.0 / (dist * dist + 0.12)
                        weightedSum += state.bandsDb.getOrElse(vIdx) { 0f } * weight
                        weightTotal += weight
                    }
                    val interpDb = if (weightTotal > 0) (weightedSum / weightTotal).toFloat() else 0f
                    val targetMb = (interpDb * 100f).coerceIn(minMb, maxMb).toInt().toShort()
                    eq.setBandLevel(hw.toShort(), targetMb)
                }
            } catch (_: Throwable) {
                // AudioEffect session may be temporarily invalid on some devices
            }
        }

        try {
            bassBoost?.let { bb ->
                bb.enabled = state.isEnabled && state.bassBoostStrength > 0
                if (bb.strengthSupported) {
                    bb.setStrength(state.bassBoostStrength.coerceIn(0, 1000).toShort())
                }
            }
        } catch (_: Throwable) {
            // Ignore unsupported bass boost on emulator audio HAL
        }

        try {
            loudnessEnhancer?.let { le ->
                val clampedPct = state.volumeBoostPercent.coerceIn(100, 200)
                val gainMb = (clampedPct - 100) * 12 // 0 .. +1200 mB (+12 dB at 200%)
                le.enabled = gainMb > 0
                le.setTargetGain(gainMb)
            }
        } catch (_: Throwable) {
            // Ignore unsupported LoudnessEnhancer on restricted audio HALs
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        loudnessEnhancer = null
        attachedSessionId = 0
    }
}
