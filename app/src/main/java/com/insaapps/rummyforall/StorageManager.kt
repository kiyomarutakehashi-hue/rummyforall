package com.insaapps.rummyforall

import android.content.Context
import android.content.SharedPreferences

class StorageManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("rummy_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PLAYER_NAME = "player_name"
    }

    fun savePlayerName(name: String) {
        prefs.edit().putString(KEY_PLAYER_NAME, name).apply()
    }

    fun getPlayerName(): String? {
        return prefs.getString(KEY_PLAYER_NAME, null)
    }

    fun hasPlayerName(): Boolean {
        return getPlayerName() != null
    }
}
