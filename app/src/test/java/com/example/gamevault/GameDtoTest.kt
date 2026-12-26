package com.example.gamevault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameDtoTest {

    @Test
    fun testGameDtoToDomainMapping() {
        println("--------------------------------------------------")
        println("[TEST 7/13] Mapiranje GameDto u Game domenski objekat")
        println("[OPIS] Pravila mapiranja: uzima prvi žanr, parsuje godinu iz datuma izdanja (YYYY), zaokružuje ocenu na 1 decimalu.")

        val dto = GameDto(
            id = 101,
            name = "The Witcher 3: Wild Hunt",
            released = "2015-05-19",
            backgroundImage = "https://example.com/witcher.jpg",
            rating = 4.667,
            genres = listOf(GenreDto("RPG"), GenreDto("Action")),
            metacritic = 93,
            esrbRating = EsrbDto("mature"),
            tags = null
        )

        val game = dto.toGame()

        assertEquals(101, game.id)
        assertEquals("The Witcher 3: Wild Hunt", game.title)
        assertEquals("RPG", game.genre)
        assertEquals(2015, game.year)
        assertEquals(4.7, game.rating, 0.01)
        assertEquals("https://example.com/witcher.jpg", game.imageUrl)

        // Testiranje podrazumevanih vrednosti (null žanr i datum)
        val emptyDto = GameDto(102, "Indie Game", null, null, 3.5, null, null, null, null)
        val emptyGame = emptyDto.toGame()

        assertEquals("Unknown", emptyGame.genre)
        assertEquals(0, emptyGame.year)

        println("[STATUS] USPEŠNO - GameDto se ispravno konvertuje u domenski model Game.")
        println("--------------------------------------------------")
    }

    @Test
    fun testExplicitContentFiltering() {
        println("--------------------------------------------------")
        println("[TEST 8/13] Filtriranje neprikladnog sadržaja: Eksplicitni sadržaj (GameDto.isAllowed)")
        println("[OPIS] Pravilo: Blokiraju se igre koje imaju ESRB 'adults-only', eksplicitne tagove (hentai, eroge, porn) ili eksplicitne reči u naslovu.")

        val adultsOnlyGame = GameDto(1, "Adult Only Game", "2020-01-01", null, 1.0, null, null, EsrbDto("adults-only"), null)
        val hentaiTagGame = GameDto(2, "Anime Adventure", "2020-01-01", null, 1.0, null, null, null, listOf(TagDto("hentai")))
        val pornTitleGame = GameDto(3, "Super Porn Quest", "2020-01-01", null, 1.0, null, null, null, null)

        assertFalse(adultsOnlyGame.isAllowed())
        assertFalse(hentaiTagGame.isAllowed())
        assertFalse(pornTitleGame.isAllowed())

        println("[STATUS] USPEŠNO - Eksplicitni sadržaj je uspešno filtriran i blokiran.")
        println("--------------------------------------------------")
    }

    @Test
    fun testSuggestiveContentFiltering() {
        println("--------------------------------------------------")
        println("[TEST 9/13] Filtriranje neprikladnog sadržaja: Sugestivni tagovi i Mainstream izuzeci")
        println("[OPIS] Pravilo: Sugestivni tagovi (nudity/nsfw) se blokiraju OSIM ako igra ima zvanični ESRB rejting ili Metacritic ocenu (npr. Cyberpunk).")

        val indieAdultGame = GameDto(4, "Unknown Adult Game", "2020-01-01", null, 1.0, null, null, null, listOf(TagDto("nudity")))
        val mainstreamGame = GameDto(5, "Cyberpunk 2077", "2020-12-10", null, 4.2, listOf(GenreDto("RPG")), 86, EsrbDto("mature"), listOf(TagDto("nudity")))

        assertFalse(indieAdultGame.isAllowed()) // Blokira neproverenu igru sa sugestivnim tagom
        assertTrue(mainstreamGame.isAllowed()) // Dozvoljava proverenu mainstream igru

        println("[STATUS] USPEŠNO - Sugestivni sadržaj se ispravno razlikuje za mainstream igre.")
        println("--------------------------------------------------")
    }

    @Test
    fun testNormalGameAllowed() {
        println("--------------------------------------------------")
        println("[TEST 10/13] Provera standardnih porodičnih/mejnstrim igara")
        println("[OPIS] Pravilo: Standardne igre bez odraslih tagova moraju proći filter bez problema.")

        val marioGame = GameDto(6, "Super Mario Odyssey", "2017-10-27", null, 4.8, listOf(GenreDto("Platformer")), 97, EsrbDto("everyone"), listOf(TagDto("3d-platformer")))

        assertTrue(marioGame.isAllowed())

        println("[STATUS] USPEŠNO - Standardne igre prolaze filter.")
        println("--------------------------------------------------")
    }
}
