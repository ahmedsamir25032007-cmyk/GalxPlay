package com.samir.galxplay.data

import android.content.SharedPreferences

data class PlayerSettings(
    val defaultResizeMode: Int = 0,          // 0 = Fit, 1 = Zoom, 2 = Fill
    val defaultLandscape: Boolean = true,
    val seekStepSeconds: Int = 10,           // 5, 10, 15, 30
    val preferredAudioLanguage: String = "Hindi", // Auto, Hindi, English, Original
    val autoNextEpisode: Boolean = true,
    val defaultStreamQuality: String = "1080p"    // Auto, 1080p, 720p, 480p
) {
    val resizeLabel: String
        get() = when (defaultResizeMode) {
            1 -> "Zoom"
            2 -> "Fill"
            else -> "Fit"
        }
}

object PlayerPreferencesStore {
    private const val KEY_RESIZE = "player_default_resize_mode"
    private const val KEY_LANDSCAPE = "player_default_landscape"
    private const val KEY_SEEK_STEP = "player_seek_step_sec"
    private const val KEY_AUDIO_LANG = "player_preferred_audio"
    private const val KEY_AUTO_NEXT = "player_auto_next_episode"
    private const val KEY_DEFAULT_QUALITY = "player_default_quality"

    fun load(prefs: SharedPreferences): PlayerSettings = PlayerSettings(
        defaultResizeMode = prefs.getInt(KEY_RESIZE, 0).coerceIn(0, 2),
        defaultLandscape = prefs.getBoolean(KEY_LANDSCAPE, true),
        seekStepSeconds = prefs.getInt(KEY_SEEK_STEP, 10).let {
            if (it in setOf(5, 10, 15, 30)) it else 10
        },
        preferredAudioLanguage = prefs.getString(KEY_AUDIO_LANG, "Hindi")
            ?.takeIf { it.isNotBlank() } ?: "Hindi",
        autoNextEpisode = prefs.getBoolean(KEY_AUTO_NEXT, true),
        defaultStreamQuality = prefs.getString(KEY_DEFAULT_QUALITY, "1080p")
            ?.takeIf { it.isNotBlank() } ?: "1080p"
    )

    fun save(prefs: SharedPreferences, settings: PlayerSettings) {
        prefs.edit()
            .putInt(KEY_RESIZE, settings.defaultResizeMode.coerceIn(0, 2))
            .putBoolean(KEY_LANDSCAPE, settings.defaultLandscape)
            .putInt(KEY_SEEK_STEP, settings.seekStepSeconds)
            .putString(KEY_AUDIO_LANG, settings.preferredAudioLanguage)
            .putBoolean(KEY_AUTO_NEXT, settings.autoNextEpisode)
            .putString(KEY_DEFAULT_QUALITY, settings.defaultStreamQuality)
            .apply()
    }
}
