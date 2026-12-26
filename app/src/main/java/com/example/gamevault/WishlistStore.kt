package com.example.gamevault

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson

/**
 * Keeps the user's vault on the device, separately for each signed-in account
 * (guests share one vault). RAWG has no user accounts, so the games themselves
 * come from the API (stored as a snapshot when added) and the status
 * (wishlist / playing / completed) is local. For signed-in accounts every change
 * is also copied to Firestore by [VaultSync].
 */
class WishlistStore(context: Context) {

    /** One saved game as written to disk and to Firestore. */
    data class Entry(val game: Game, val status: String, val addedAt: Long = 0L)

    private val prefs = context.applicationContext.getSharedPreferences(
        "wishlist_" + (FirebaseAuth.getInstance().currentUser?.uid ?: "guest"),
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    private fun readEntries(): List<Entry> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            gson.fromJson(json, Array<Entry>::class.java).toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun Entry.toItem(): WishlistItem? {
        val parsed = runCatching { GameStatus.valueOf(status) }.getOrNull() ?: return null
        return WishlistItem(game, parsed)
    }

    fun getAll(): List<WishlistItem> = readEntries().mapNotNull { it.toItem() }

    fun contains(id: Int) = readEntries().any { it.game.id == id }

    fun add(game: Game, status: GameStatus = GameStatus.WISHLIST) {
        if (contains(game.id)) return
        val entry = Entry(game, status.name, System.currentTimeMillis())
        save(listOf(entry) + readEntries()) // newest first
        VaultSync.upsert(entry)
    }

    fun remove(id: Int) {
        save(readEntries().filter { it.game.id != id })
        VaultSync.delete(id)
    }

    fun removeWhere(predicate: (WishlistItem) -> Boolean) {
        val (gone, keep) = readEntries().partition { entry ->
            entry.toItem()?.let(predicate) == true
        }
        save(keep)
        gone.forEach { VaultSync.delete(it.game.id) }
    }

    fun clear() {
        prefs.edit().remove(KEY).apply()
        VaultSync.deleteAll { }
    }

    fun setStatus(id: Int, status: GameStatus) {
        var changed: Entry? = null
        save(readEntries().map {
            if (it.game.id == id) it.copy(status = status.name).also { updated -> changed = updated } else it
        })
        changed?.let { VaultSync.upsert(it) }
    }

    /** Copies everything on this device to the cloud (first sign-in on an account). */
    fun uploadAll() {
        readEntries().forEach { VaultSync.upsert(it) }
    }

    /** Replaces the local vault with the cloud copy. Does not write back to the cloud. */
    fun replaceAll(entries: List<Entry>) = save(entries)

    private fun save(entries: List<Entry>) {
        prefs.edit().putString(KEY, gson.toJson(entries)).apply()
    }

    private companion object {
        const val KEY = "items"
    }
}
