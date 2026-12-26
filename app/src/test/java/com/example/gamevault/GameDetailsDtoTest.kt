package com.example.gamevault

import org.junit.Assert.assertEquals
import org.junit.Test

class GameDetailsDtoTest {

    @Test
    fun testGameDetailsMapping() {
        println("--------------------------------------------------")
        println("[TEST 11/13] Mapiranje detalja igre (GameDetailsDto.toGame)")
        println("[OPIS] Konverzija celokupnog API modela detalja igre u domenski objekat Game.")

        val detailsDto = GameDetailsDto(
            id = 500,
            name = "Elden Ring",
            descriptionRaw = "A fantasy action RPG game.",
            released = "2022-02-25",
            backgroundImage = "https://example.com/eldenring.jpg",
            rating = 4.88,
            metacritic = 96,
            genres = listOf(GenreDto("Action RPG")),
            platforms = listOf(PlatformEntryDto(PlatformDto("PC"))),
            developers = listOf(DeveloperDto("FromSoftware"))
        )

        val game = detailsDto.toGame()

        assertEquals(500, game.id)
        assertEquals("Elden Ring", game.title)
        assertEquals("Action RPG", game.genre)
        assertEquals(2022, game.year)
        assertEquals(4.9, game.rating, 0.01)

        println("[STATUS] USPEŠNO - Detalji igre su ispravno mapirani u domenski model.")
        println("--------------------------------------------------")
    }
}
