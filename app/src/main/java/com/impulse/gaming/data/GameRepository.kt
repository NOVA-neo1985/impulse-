package com.impulse.gaming.data

import android.content.Context

class GameRepository(context: Context) {
    private val prefs = context.getSharedPreferences("games", Context.MODE_PRIVATE)

    fun getGames(): Set<String> =
        prefs.getStringSet("selected", emptySet()) ?: emptySet()

    fun setGames(games: Set<String>) {
        prefs.edit().putStringSet("selected", games.toSet()).apply()
    }
}