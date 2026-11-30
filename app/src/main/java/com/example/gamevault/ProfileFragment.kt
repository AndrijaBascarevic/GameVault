package com.example.gamevault

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_login)
        }
    }

    override fun onResume() {
        super.onResume()
        val items = WishlistStore(requireContext()).getAll()
        val root = requireView()
        root.findViewById<TextView>(R.id.tvStatVault).text = items.size.toString()
        root.findViewById<TextView>(R.id.tvStatWishlist).text =
            items.count { it.status == GameStatus.WISHLIST }.toString()
        root.findViewById<TextView>(R.id.tvStatCompleted).text =
            items.count { it.status == GameStatus.COMPLETED }.toString()
    }
}
