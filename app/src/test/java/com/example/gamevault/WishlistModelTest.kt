package com.example.gamevault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class WishlistModelTest {

    @Test
    fun testWishlistModelAndStatus() {
        println("--------------------------------------------------")
        println("[TEST 12/13] Wishlist stavke i GameStatus enum")
        println("[OPIS] Proverava nazive statusa (Wishlist, Playing, Completed) i kreiranje nove kopije stavke pri promeni statusa.")

        // 1. Provera enum varijabli i natpisa
        assertEquals("Wishlist", GameStatus.WISHLIST.label)
        assertEquals("Playing", GameStatus.PLAYING.label)
        assertEquals("Completed", GameStatus.COMPLETED.label)

        // 2. Provera ažuriranja statusa stavke u listi želja (Immutability pattern)
        val game = Game(1, "Hades", "Action", 2020, 4.8, "https://example.com/hades.jpg")
        val item = WishlistItem(game, GameStatus.WISHLIST)
        val updatedItem = item.copy(status = GameStatus.PLAYING)

        assertEquals(GameStatus.WISHLIST, item.status)
        assertEquals(GameStatus.PLAYING, updatedItem.status)
        assertNotEquals(item, updatedItem)

        println("[STATUS] USPEŠNO - Wishlist model i statusi funkcionišu ispravno.")
        println("--------------------------------------------------")
    }
}
