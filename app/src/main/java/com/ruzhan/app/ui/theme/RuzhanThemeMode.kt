package com.ruzhan.app.ui.theme

/**
 * User-selected appearance policy. The stored values are stable preferences,
 * not localized UI labels.
 */
enum class RuzhanThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromStoredValue(value: String?): RuzhanThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}
