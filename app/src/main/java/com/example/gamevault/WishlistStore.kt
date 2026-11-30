package com.example.gamevault

import android.content.Context
import com.google.gson.Gson

/**
 * Keeps the user's vault on the device. RAWG has no user accounts, so the games
 * themselves come from the API (stored as a snapshot when added) and the status
 * (wishlist / playing / completed) is local.
 */
class WishlistStore(context: Context) {

    private data class Stored(val game: Game, val status: String)

    private val prefs = context.applicationContext
        .getSharedPreferences("wishlist", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getAll(): List<WishlistItem> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            gson.fromJson(json, Array<Stored>::class.java).map {
                WishlistItem(it.game, GameStatus.valueOf(it.status))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun contains(id: Int) = getAll().any { it.game.id == id }

    fun add(game: Game, status: GameStatus = GameStatus.WISHLIST) {
        if (contains(game.id)) return
        save(listOf(WishlistItem(game, status)) + getAll()) // newest first
    }

    fun remove(id: Int) = save(getAll().filter { it.game.id != id })

    fun setStatus(id: Int, status: GameStatus) =
        save(getAll().map { if (it.game.id == id) it.copy(status = status) else it })

    private fun save(items: List<WishlistItem>) {
        val stored = items.map { Stored(it.game, it.status.name) }
        prefs.edit().putString(KEY, gson.toJson(stored)).apply()
    }

    private companion object {
        const val KEY = "items"
    }
}
