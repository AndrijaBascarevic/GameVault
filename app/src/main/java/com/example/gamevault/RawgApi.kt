package com.example.gamevault

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RawgApi {
    @GET("games")
    suspend fun getGames(
        @Query("key") key: String,
        @Query("ordering") ordering: String? = null,
        @Query("page_size") pageSize: Int = 10,
        @Query("search") search: String? = null,
        @Query("genres") genres: String? = null,
        @Query("page") page: Int? = null,
        @Query("dates") dates: String? = null
    ): GamesResponse

    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") id: Int,
        @Query("key") key: String
    ): GameDetailsDto

    @GET("games/{id}/screenshots")
    suspend fun getScreenshots(
        @Path("id") id: Int,
        @Query("key") key: String
    ): ScreenshotsResponse
}
