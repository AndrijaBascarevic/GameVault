package com.example.gamevault

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GamesPage(val games: List<Game>, val hasNext: Boolean)

class GameRepository(private val api: RawgApi = RetrofitClient.api) {

    suspend fun getTopRated(): List<Game> =
        api.getGames(Constants.API_KEY, ordering = "-rating", pageSize = 40)
            .results.filter { it.isAllowed() }.take(10).map { it.toGame() }

    suspend fun getWorthYourTime(): List<Game> =
        api.getGames(Constants.API_KEY, ordering = "-metacritic", pageSize = 40)
            .results.filter { it.isAllowed() }.take(20).map { it.toGame() }

    /** One page of games, with explicit adult titles already filtered out. */
    suspend fun getGames(
        ordering: String? = null,
        genre: String? = null,
        search: String? = null,
        page: Int = 1,
        pageSize: Int = 40,
        releasedOnly: Boolean = false
    ): GamesPage {
        val dates = if (releasedOnly) {
            "2000-01-01," + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        } else null
        val response = api.getGames(
            Constants.API_KEY,
            ordering = ordering,
            pageSize = pageSize,
            search = search,
            genres = genre,
            page = page,
            dates = dates
        )
        return GamesPage(
            games = response.results.filter { it.isAllowed() }.map { it.toGame() },
            hasNext = response.next != null
        )
    }

    suspend fun getGameDetails(id: Int): GameDetailsDto =
        api.getGameDetails(id, Constants.API_KEY)

    suspend fun getScreenshots(id: Int): List<String> =
        api.getScreenshots(id, Constants.API_KEY).results.map { it.image }
}
