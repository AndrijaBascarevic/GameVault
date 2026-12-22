package com.example.gamevault

import com.google.gson.annotations.SerializedName

data class GamesResponse(
    val results: List<GameDto>,
    val next: String? = null
)

data class GameDto(
    val id: Int,
    val name: String,
    val released: String?,
    @SerializedName("background_image") val backgroundImage: String?,
    val rating: Double,
    val genres: List<GenreDto>?,
    val metacritic: Int?,
    @SerializedName("esrb_rating") val esrbRating: EsrbDto?,
    val tags: List<TagDto>?
)

data class GenreDto(val name: String)
data class EsrbDto(val slug: String?)
data class TagDto(val slug: String?)

fun GameDto.toGame() = Game(
    id = id,
    title = name,
    genre = genres?.firstOrNull()?.name ?: "Unknown",
    year = released?.take(4)?.toIntOrNull() ?: 0,
    rating = Math.round(rating * 10) / 10.0,
    imageUrl = backgroundImage
)

// Tags that only appear on dedicated adult games.
private val explicitTags = setOf("hentai", "eroge", "porn", "pornography")

// Tags that mainstream games also get (e.g. Baldur's Gate 3 has optional nudity).
private val suggestiveTags = setOf("nsfw", "sexual-content", "nudity", "erotic", "adult")

private val explicitWords = listOf("hentai", "porn")

/**
 * Hides only games that are clearly adult-only content:
 *  - rated Adults Only by ESRB, or
 *  - tagged with an explicit-only tag (hentai, eroge...), or
 *  - named like one, or
 *  - tagged as sexual/nudity AND have neither an ESRB rating nor a Metacritic score,
 *    which is how mainstream games with optional nudity differ from adult titles.
 */
fun GameDto.isAllowed(): Boolean {
    val slugs = tags.orEmpty().mapNotNull { it.slug?.lowercase() }.toSet()

    if (esrbRating?.slug == "adults-only") return false
    if (slugs.any { it in explicitTags }) return false
    if (explicitWords.any { name.contains(it, ignoreCase = true) }) return false

    val looksAdult = slugs.any { it in suggestiveTags }
    val isMainstream = esrbRating != null || metacritic != null
    return !(looksAdult && !isMainstream)
}
