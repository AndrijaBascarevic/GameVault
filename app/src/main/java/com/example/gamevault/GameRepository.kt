package com.example.gamevault

class GameRepository(private val api: RawgApi = RetrofitClient.api) {

    // Ask for extra results because some get filtered out, then trim to the size we show.
    suspend fun getTopRated(): List<Game> =
        api.getGames(Constants.API_KEY, ordering = "-rating", pageSize = 40)
            .results.filter { it.isAllowed() }.take(10).map { it.toGame() }

    suspend fun getWorthYourTime(): List<Game> =
        api.getGames(Constants.API_KEY, ordering = "-metacritic", pageSize = 40)
            .results.filter { it.isAllowed() }.take(20).map { it.toGame() }

    suspend fun getGameDetails(id: Int): GameDetailsDto =
        api.getGameDetails(id, Constants.API_KEY)

    suspend fun getScreenshots(id: Int): List<String> =
        api.getScreenshots(id, Constants.API_KEY).results.map { it.image }
}
