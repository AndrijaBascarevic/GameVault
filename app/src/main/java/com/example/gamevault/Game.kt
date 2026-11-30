package com.example.gamevault

data class Game(
    val id: Int,
    val title: String,
    val genre: String,
    val year: Int,
    val rating: Double,
    val imageUrl: String?
)