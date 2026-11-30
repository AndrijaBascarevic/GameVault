package com.example.gamevault

class GameRepository(private val api: RawgApi = RetrofitClient.api) {

    suspend fun getTopRated(): List<Game> =
        api.getGames(Constants.API_KEY, ordering = "-rating", pageSize = 10)
            .results.map { it.toGame() }

    suspend fun getWorthYourTime(): List<Game> =
        api.getGames(Constants.API_KEY, ordering = "-metacritic", pageSize = 20)
            .results.map { it.toGame() }

    suspend fun getGameDetails(id: Int): GameDetailsDto =
        api.getGameDetails(id, Constants.API_KEY)

    suspend fun getScreenshots(id: Int): List<String> =
        api.getScreenshots(id, Constants.API_KEY).results.map { it.image }
}
