package com.example.gamevault

enum class GameStatus(val label: String, val bgColor: Int, val textColor: Int) {
    WISHLIST("Wishlist", R.color.chip_wishlist_bg, R.color.chip_wishlist_text),
    PLAYING("Playing", R.color.chip_playing_bg, R.color.chip_playing_text),
    COMPLETED("Completed", R.color.chip_completed_bg, R.color.chip_completed_text)
}

data class WishlistItem(
    val game: Game,
    val status: GameStatus
)