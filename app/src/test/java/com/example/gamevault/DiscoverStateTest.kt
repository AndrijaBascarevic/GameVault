package com.example.gamevault

import org.junit.Assert.assertEquals
import org.junit.Test

class DiscoverStateTest {

    @Test
    fun testUiStateClasses() {
        println("--------------------------------------------------")
        println("[TEST 13/13] UI State klase za Discover i Details ekrane")
        println("[OPIS] Proverava kreiranje i strukturiranje UI stanja za učitavanje igara (Success, Error).")

        // 1. DiscoverState Success
        val topGames = listOf(Game(1, "God of War", "Action", 2018, 4.9, null))
        val worthGames = listOf(Game(2, "Portal 2", "Puzzle", 2011, 4.8, null))
        val discoverSuccess = DiscoverState.Success(topRated = topGames, worthYourTime = worthGames)

        assertEquals(1, discoverSuccess.topRated.size)
        assertEquals("God of War", discoverSuccess.topRated[0].title)

        // 2. DiscoverState Error
        val discoverError = DiscoverState.Error("Couldn't load games. Tap to retry.")
        assertEquals("Couldn't load games. Tap to retry.", discoverError.message)

        // 3. DetailsState Success
        val details = GameDetailsDto(10, "Celeste", "Platformer", "2018-01-25", null, 4.7, 88, null, null, null)
        val detailsSuccess = DetailsState.Success(details = details, screenshots = listOf("shot1.jpg"))

        assertEquals(10, detailsSuccess.details.id)
        assertEquals(1, detailsSuccess.screenshots.size)

        println("[STATUS] USPEŠNO - UI State klase ispravno prenose podatke i greške.")
        println("--------------------------------------------------")
    }
}
