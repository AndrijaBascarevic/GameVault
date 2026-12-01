package com.example.gamevault

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindUser(view)

        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            findNavController().navigate(R.id.action_profile_to_login)
        }
    }

    private fun bindUser(view: View) {
        val user = FirebaseAuth.getInstance().currentUser
        val name = user?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.email?.substringBefore('@')
            ?: "Guest"

        view.findViewById<TextView>(R.id.tvName).text = name
        view.findViewById<TextView>(R.id.tvEmail).text = user?.email ?: "Not signed in"
        view.findViewById<TextView>(R.id.tvInitials).text = name
            .split(' ', '.', '_', '-')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "G" }

        val created = user?.metadata?.creationTimestamp
        view.findViewById<TextView>(R.id.tvSince).text = if (created != null) {
            "Player since " + SimpleDateFormat("MMMM yyyy", Locale.US).format(Date(created))
        } else {
            "Browsing as a guest"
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
