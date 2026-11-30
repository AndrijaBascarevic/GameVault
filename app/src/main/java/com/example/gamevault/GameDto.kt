package com.example.gamevault

import com.google.gson.annotations.SerializedName

data class GamesResponse(val results: List<GameDto>)

data class GameDto(
    val id: Int,
    val name: String,
    val released: String?,
    @SerializedName("background_image") val backgroundImage: String?,
    val rating: Double,
    val genres: List<GenreDto>?
)

data class GenreDto(val name: String)

fun GameDto.toGame() = Game(
    id = id,
    title = name,
    genre = genres?.firstOrNull()?.name ?: "Unknown",
    year = released?.take(4)?.toIntOrNull() ?: 0,
    rating = Math.round(rating * 10) / 10.0,
    imageUrl = backgroundImage
)