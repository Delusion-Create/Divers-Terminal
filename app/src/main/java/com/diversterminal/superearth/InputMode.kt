package com.diversterminal.superearth

/** The three command-entry layouts available from the terminal menu. */
enum class InputMode(val storageValue: String) {
    GESTURE("gesture"),
    FULL_SCREEN_GESTURE("full_screen_gesture"),
    D_PAD("d_pad");

    fun next(): InputMode = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromStorageValue(value: String?): InputMode =
            entries.firstOrNull { it.storageValue == value } ?: GESTURE
    }
}
