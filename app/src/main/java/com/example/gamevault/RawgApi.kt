package com.example.gamevault

import retrofit2.http.GET
import retrofit2.http.Query

interface RawgApi {
    @GET("games")
    suspend fun getGames(
        @Query("key") key: String,
        @Query("ordering") ordering: String? = null,
        @Query("page_size") pageSize: Int = 10,
        @Query("search") search: String? = null,
        @Query("genres") genres: String? = null
    ): GamesResponse
}