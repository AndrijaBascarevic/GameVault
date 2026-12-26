package com.example.gamevault

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Cloud copy of the vault, stored in Firestore at users/{uid}/vault/{gameId}.
 *
 * The phone keeps a local copy ([WishlistStore]) so the app is instant and works offline.
 * Every change is also written to Firestore (the SDK queues writes while offline), and when
 * an account signs in the cloud copy is pulled down and replaces the local one.
 * Guests have no account, so nothing is synced for them.
 */
object VaultSync {

    private const val TAG = "VaultSync"

    private val _changes = MutableLiveData(0L)

    /** Fires after a pull replaced the local vault, so open screens can refresh. */
    val changes: LiveData<Long> = _changes

    private fun uid(): String? = FirebaseAuth.getInstance().currentUser?.uid

    private fun collection(): CollectionReference? {
        val uid = uid() ?: return null
        return FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("vault")
    }

    fun upsert(entry: WishlistStore.Entry) {
        val col = collection() ?: return
        col.document(entry.game.id.toString())
            .set(
                mapOf(
                    "id" to entry.game.id,
                    "title" to entry.game.title,
                    "genre" to entry.game.genre,
                    "year" to entry.game.year,
                    "rating" to entry.game.rating,
                    "imageUrl" to entry.game.imageUrl,
                    "status" to entry.status,
                    "addedAt" to entry.addedAt
                )
            )
            .addOnFailureListener { Log.w(TAG, "Could not save game ${entry.game.id}", it) }
    }

    fun delete(id: Int) {
        collection()?.document(id.toString())?.delete()
            ?.addOnFailureListener { Log.w(TAG, "Could not delete game $id", it) }
    }

    /** Deletes the whole cloud vault of the signed-in account, then calls [onDone]. */
    fun deleteAll(onDone: () -> Unit) {
        val col = collection()
        if (col == null) {
            onDone()
            return
        }
        col.get().addOnCompleteListener { task ->
            val docs = if (task.isSuccessful) task.result.documents else emptyList()
            val chunks = docs.chunked(400)
            if (chunks.isEmpty()) {
                if (!task.isSuccessful) Log.w(TAG, "Could not read vault to delete", task.exception)
                onDone()
                return@addOnCompleteListener
            }
            var remaining = chunks.size
            val db = FirebaseFirestore.getInstance()
            chunks.forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().addOnCompleteListener {
                    remaining--
                    if (remaining == 0) onDone()
                }
            }
        }
    }

    /**
     * Loads the cloud vault. If the account has none yet (first sign-in), what is already
     * on the phone is uploaded instead, so nothing is lost.
     */
    fun pull(context: Context) {
        val col = collection() ?: return
        val startedFor = uid()
        col.get().addOnCompleteListener { task ->
            // The user may have logged out or switched account while this was loading.
            if (uid() != startedFor) return@addOnCompleteListener
            if (!task.isSuccessful) {
                Log.w(TAG, "Could not load vault", task.exception)
                return@addOnCompleteListener
            }
            val store = WishlistStore(context)
            val remote = task.result.documents.mapNotNull { it.toEntry() }
            if (remote.isEmpty()) {
                store.uploadAll()
            } else {
                store.replaceAll(remote.sortedByDescending { it.addedAt })
                _changes.value = System.currentTimeMillis()
            }
        }
    }

    private fun DocumentSnapshot.toEntry(): WishlistStore.Entry? {
        val id = getLong("id")?.toInt() ?: return null
        val title = getString("title") ?: return null
        val game = Game(
            id = id,
            title = title,
            genre = getString("genre") ?: "Unknown",
            year = getLong("year")?.toInt() ?: 0,
            rating = getDouble("rating") ?: 0.0,
            imageUrl = getString("imageUrl")
        )
        return WishlistStore.Entry(
            game = game,
            status = getString("status") ?: GameStatus.WISHLIST.name,
            addedAt = getLong("addedAt") ?: 0L
        )
    }
}
