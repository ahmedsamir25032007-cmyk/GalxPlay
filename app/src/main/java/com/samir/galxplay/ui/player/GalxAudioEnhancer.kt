package com.samir.galxplay.ui.player

import android.media.audiofx.LoudnessEnhancer

enum class DialogueBoostLevel(val label: String, val shortLabel: String, val gainMb: Int) {
    OFF("Off (Original)", "OFF", 0),
    SOFT("Soft (+4 dB)", "+4dB", 400),
    VOICE("Cinema Voice (+8 dB)", "+8dB", 800),
    MAX("Night Boost (+12 dB)", "+12dB", 1200);

    companion object {
        fun fromName(raw: String?): DialogueBoostLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OFF
    }
}

/**
 * Safe hardware-friendly Dialogue / Loudness Enhancer attached to ExoPlayer's audioSessionId.
 * Helps make movie dialogue crisp on phone speakers even when playing 5.1 downmixed audio.
 */
class GalxAudioEnhancer {
    private var enhancer: LoudnessEnhancer? = null
    private var attachedSessionId: Int = 0
    private var currentLevel: DialogueBoostLevel = DialogueBoostLevel.OFF

    fun apply(audioSessionId: Int, level: DialogueBoostLevel) {
        currentLevel = level
        if (audioSessionId <= 0) return

        try {
            if (enhancer == null || attachedSessionId != audioSessionId) {
                releaseInternal()
                enhancer = LoudnessEnhancer(audioSessionId)
                attachedSessionId = audioSessionId
            }
            val fx = enhancer ?: return
            if (level == DialogueBoostLevel.OFF) {
                fx.setTargetGain(0)
                fx.enabled = false
            } else {
                fx.setTargetGain(level.gainMb)
                fx.enabled = true
            }
        } catch (_: Throwable) {
            releaseInternal()
        }
    }

    fun current(): DialogueBoostLevel = currentLevel

    fun release() {
        releaseInternal()
    }

    private fun releaseInternal() {
        runCatching { enhancer?.enabled = false }
        runCatching { enhancer?.release() }
        enhancer = null
        attachedSessionId = 0
    }
}
