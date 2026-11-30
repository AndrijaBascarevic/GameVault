package com.example.gamevault

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView

class WishlistFragment : Fragment(R.layout.fragment_wishlist) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val items = listOf(
            WishlistItem(
                Game(1,"Elden Ring", "Action RPG", 2022, 4.8, null),
                GameStatus.WISHLIST
            ),
            WishlistItem(
                Game(2,"Hades", "Roguelike", 2020, 4.8, null),
                GameStatus.PLAYING
            ),
            WishlistItem(
                Game(3,"Hollow Knight", "Metroidvania", 2017, 4.7, null),
                GameStatus.COMPLETED
            ),
            WishlistItem(
                Game(4,"Cyberpunk 2077", "RPG", 2020, 4.2, null),
                GameStatus.WISHLIST
            )
        )

        view.findViewById<RecyclerView>(R.id.rvWishlist).adapter =
            WishlistAdapter(items) {
                findNavController().navigate(R.id.action_wishlist_to_details)
            }
    }
}