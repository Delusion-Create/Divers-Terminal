package com.diversterminal.superearth

import android.content.Context

class TerminalSettings(context: Context) {
    private val preferences = context.getSharedPreferences("terminal_settings", Context.MODE_PRIVATE)

    /**
     * Fresh installs start with the familiar gesture panel. Existing installs keep their
     * old D-pad/gesture choice until the user changes it from the menu.
     */
    var inputMode: InputMode
        get() = when {
            preferences.contains("input_mode") ->
                InputMode.fromStorageValue(preferences.getString("input_mode", null))
            preferences.contains("gesture_mode") ->
                if (preferences.getBoolean("gesture_mode", false)) InputMode.GESTURE else InputMode.D_PAD
            else -> InputMode.GESTURE
        }
        set(value) = preferences.edit().putString("input_mode", value.storageValue).apply()

    var chineseUi: Boolean
        get() = preferences.getBoolean("chinese_ui", true)
        set(value) = preferences.edit().putBoolean("chinese_ui", value).apply()

    var chineseVoice: Boolean
        get() = preferences.getBoolean("chinese_voice", true)
        set(value) = preferences.edit().putBoolean("chinese_voice", value).apply()

    var helldiverVoice: Int
        get() = preferences.getInt("helldiver_voice", 1).coerceIn(1, 4)
        set(value) = preferences.edit().putInt("helldiver_voice", value.coerceIn(1, 4)).apply()

    var audioEnabled: Boolean
        get() = preferences.getBoolean("audio_enabled", true)
        set(value) = preferences.edit().putBoolean("audio_enabled", value).apply()

    var vibrationEnabled: Boolean
        get() = preferences.getBoolean("vibration_enabled", true)
        set(value) = preferences.edit().putBoolean("vibration_enabled", value).apply()
}
