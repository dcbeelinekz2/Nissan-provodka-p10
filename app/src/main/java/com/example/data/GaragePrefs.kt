package com.example.data

import android.content.Context
import android.content.SharedPreferences

enum class PinCheckStatus(val key: String) {
    UNCHECKED("none"),
    OK("ok"),
    ISSUE("issue");

    companion object {
        fun fromKey(key: String?): PinCheckStatus =
            entries.firstOrNull { it.key == key } ?: UNCHECKED
    }
}

class GaragePrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadStatuses(): Map<Int, PinCheckStatus> {
        val result = mutableMapOf<Int, PinCheckStatus>()
        WiringData.pins.keys.forEach { pin ->
            val raw = prefs.getString("$KEY_STATUS_PREFIX$pin", null)
            val status = PinCheckStatus.fromKey(raw)
            if (status != PinCheckStatus.UNCHECKED) {
                result[pin] = status
            }
        }
        return result
    }

    fun saveStatus(pin: Int, status: PinCheckStatus) {
        val editor = prefs.edit()
        if (status == PinCheckStatus.UNCHECKED) {
            editor.remove("$KEY_STATUS_PREFIX$pin")
        } else {
            editor.putString("$KEY_STATUS_PREFIX$pin", status.key)
        }
        editor.apply()
    }

    fun loadNotes(): Map<Int, String> {
        val result = mutableMapOf<Int, String>()
        WiringData.pins.keys.forEach { pin ->
            val note = prefs.getString("$KEY_NOTE_PREFIX$pin", null)?.trim()
            if (!note.isNullOrEmpty()) {
                result[pin] = note
            }
        }
        return result
    }

    fun saveNote(pin: Int, note: String) {
        val editor = prefs.edit()
        val cleaned = note.trim()
        if (cleaned.isEmpty()) {
            editor.remove("$KEY_NOTE_PREFIX$pin")
        } else {
            editor.putString("$KEY_NOTE_PREFIX$pin", cleaned)
        }
        editor.apply()
    }

    fun loadFavorites(): Set<Int> {
        val raw = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.filter { it in WiringData.pins }.toSet()
    }

    fun saveFavorites(favorites: Set<Int>) {
        prefs.edit()
            .putStringSet(KEY_FAVORITES, favorites.map { it.toString() }.toSet())
            .apply()
    }

    fun loadKeepScreenOn(): Boolean = prefs.getBoolean(KEY_KEEP_SCREEN_ON, false)

    fun saveKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
    }

    fun clearChecklistAndNotes() {
        val editor = prefs.edit()
        WiringData.pins.keys.forEach { pin ->
            editor.remove("$KEY_STATUS_PREFIX$pin")
            editor.remove("$KEY_NOTE_PREFIX$pin")
        }
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "provodka_p10_garage_prefs"
        private const val KEY_STATUS_PREFIX = "pin_status_"
        private const val KEY_NOTE_PREFIX = "pin_note_"
        private const val KEY_FAVORITES = "favorite_pins"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
    }
}
