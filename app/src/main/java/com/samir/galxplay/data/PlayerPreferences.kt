package com.samir.galxplay.data

import android.content.SharedPreferences

data class PlayerSettings(
    val defaultResizeMode: Int = 0,               // 0 = Fit, 1 = Zoom, 2 = Fill
    val defaultLandscape: Boolean = true,
    val seekStepSeconds: Int = 10,                // 5, 10, 15, 30
    val skipIntroSeconds: Int = 85,               // 30, 45, 60, 85, 90, 120
    val autoSkipIntro: Boolean = true,            // AniSkip + TheIntroDB + provider skip button
    val videoEnhancePreset: String = "OFF",       // OFF, CINEMA, VIVID, NIGHT, WARM
    val hideAdultHistory: Boolean = true,         // Hide 18+ providers from Continue Watching & Tickets
    val preferredAudioLanguage: String = "Hindi", // Auto, Hindi, English, Original
    val autoNextEpisode: Boolean = true,
    val defaultStreamQuality: String = "1080p",   // Auto, 1080p, 720p, 480p
    val subtitleSizeFraction: Float = 0.054f,     // 0.036f .. 0.086f
    val subtitleBottomPadding: Float = 0.08f,     // 0.02f .. 0.38f
    val subtitleColorIndex: Int = 0,              // 0 = White, 1 = Cinema Yellow, 2 = Soft Cyan
    val subtitleBgMode: Int = 0,                  // 0 = Transparent (Outline), 1 = Soft Glass, 2 = Cinema Box
    val dialogueBoost: String = "OFF"             // OFF, SOFT, VOICE, MAX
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
    private const val KEY_SKIP_INTRO = "player_skip_intro_sec"
    private const val KEY_AUTO_SKIP_INTRO = "player_auto_skip_intro"
    private const val KEY_VIDEO_ENHANCE = "player_video_enhance_preset"
    private const val KEY_HIDE_ADULT_HISTORY = "player_hide_adult_history"
    private const val KEY_AUDIO_LANG = "player_preferred_audio"
    private const val KEY_AUTO_NEXT = "player_auto_next_episode"
    private const val KEY_DEFAULT_QUALITY = "player_default_quality"
    private const val KEY_SUB_SIZE = "player_sub_size_fraction"
    private const val KEY_SUB_POS = "player_sub_bottom_padding"
    private const val KEY_SUB_COLOR = "player_sub_color_index"
    private const val KEY_SUB_BG = "player_sub_bg_mode"
    private const val KEY_VOICE_BOOST = "player_dialogue_boost"

    fun load(prefs: SharedPreferences): PlayerSettings = PlayerSettings(
        defaultResizeMode = prefs.getInt(KEY_RESIZE, 0).coerceIn(0, 2),
        defaultLandscape = prefs.getBoolean(KEY_LANDSCAPE, true),
        seekStepSeconds = prefs.getInt(KEY_SEEK_STEP, 10).let {
            if (it in setOf(5, 10, 15, 30)) it else 10
        },
        skipIntroSeconds = prefs.getInt(KEY_SKIP_INTRO, 85).let {
            if (it in setOf(30, 45, 60, 85, 90, 120)) it else 85
        },
        autoSkipIntro = prefs.getBoolean(KEY_AUTO_SKIP_INTRO, true),
        videoEnhancePreset = prefs.getString(KEY_VIDEO_ENHANCE, "OFF")
            ?.takeIf { it.isNotBlank() } ?: "OFF",
        hideAdultHistory = prefs.getBoolean(KEY_HIDE_ADULT_HISTORY, true),
        preferredAudioLanguage = prefs.getString(KEY_AUDIO_LANG, "Hindi")
            ?.takeIf { it.isNotBlank() } ?: "Hindi",
        autoNextEpisode = prefs.getBoolean(KEY_AUTO_NEXT, true),
        defaultStreamQuality = prefs.getString(KEY_DEFAULT_QUALITY, "1080p")
            ?.takeIf { it.isNotBlank() } ?: "1080p",
        subtitleSizeFraction = prefs.getFloat(KEY_SUB_SIZE, 0.054f).coerceIn(0.036f, 0.086f),
        subtitleBottomPadding = prefs.getFloat(KEY_SUB_POS, 0.08f).coerceIn(0.02f, 0.38f),
        subtitleColorIndex = prefs.getInt(KEY_SUB_COLOR, 0).coerceIn(0, 2),
        subtitleBgMode = prefs.getInt(KEY_SUB_BG, 0).coerceIn(0, 2),
        dialogueBoost = prefs.getString(KEY_VOICE_BOOST, "OFF")
            ?.takeIf { it.isNotBlank() } ?: "OFF"
    )

    fun save(prefs: SharedPreferences, settings: PlayerSettings) {
        prefs.edit()
            .putInt(KEY_RESIZE, settings.defaultResizeMode.coerceIn(0, 2))
            .putBoolean(KEY_LANDSCAPE, settings.defaultLandscape)
            .putInt(KEY_SEEK_STEP, settings.seekStepSeconds)
            .putInt(KEY_SKIP_INTRO, settings.skipIntroSeconds)
            .putBoolean(KEY_AUTO_SKIP_INTRO, settings.autoSkipIntro)
            .putString(KEY_VIDEO_ENHANCE, settings.videoEnhancePreset)
            .putBoolean(KEY_HIDE_ADULT_HISTORY, settings.hideAdultHistory)
            .putString(KEY_AUDIO_LANG, settings.preferredAudioLanguage)
            .putBoolean(KEY_AUTO_NEXT, settings.autoNextEpisode)
            .putString(KEY_DEFAULT_QUALITY, settings.defaultStreamQuality)
            .putFloat(KEY_SUB_SIZE, settings.subtitleSizeFraction.coerceIn(0.036f, 0.086f))
            .putFloat(KEY_SUB_POS, settings.subtitleBottomPadding.coerceIn(0.02f, 0.38f))
            .putInt(KEY_SUB_COLOR, settings.subtitleColorIndex.coerceIn(0, 2))
            .putInt(KEY_SUB_BG, settings.subtitleBgMode.coerceIn(0, 2))
            .putString(KEY_VOICE_BOOST, settings.dialogueBoost)
            .apply()
    }
}
