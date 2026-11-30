package com.example.gamevault

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class RegisterFragment : Fragment(R.layout.fragment_register) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nav = findNavController()

        view.findViewById<View>(R.id.btnCreateAccount).setOnClickListener {
            nav.navigate(R.id.action_register_to_discover)
        }
        view.findViewById<View>(R.id.tvLogin).setOnClickListener {
            nav.popBackStack()
        }
    }
}