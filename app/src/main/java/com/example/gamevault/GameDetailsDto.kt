package com.example.gamevault

import com.google.gson.annotations.SerializedName

data class GameDetailsDto(
    val id: Int,
    val name: String,
    @SerializedName("description_raw") val descriptionRaw: String?,
    val released: String?,
    @SerializedName("background_image") val backgroundImage: String?,
    val rating: Double,
    val metacritic: Int?,
    val genres: List<GenreDto>?,
    val platforms: List<PlatformEntryDto>?,
    val developers: List<DeveloperDto>?,
    val slug: String? = null
)

data class PlatformEntryDto(val platform: PlatformDto)
data class PlatformDto(val name: String)
data class DeveloperDto(val name: String)

data class ScreenshotsResponse(val results: List<ScreenshotDto>)
data class ScreenshotDto(val image: String)

fun GameDetailsDto.toGame() = Game(
    id = id,
    title = name,
    genre = genres?.firstOrNull()?.name ?: "Unknown",
    year = released?.take(4)?.toIntOrNull() ?: 0,
    rating = Math.round(rating * 10) / 10.0,
    imageUrl = backgroundImage
)
