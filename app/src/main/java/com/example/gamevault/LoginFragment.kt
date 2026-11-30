package com.example.gamevault

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class LoginFragment : Fragment(R.layout.fragment_login) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nav = findNavController()

        view.findViewById<View>(R.id.btnLogin).setOnClickListener {
            nav.navigate(R.id.action_login_to_discover)
        }
        view.findViewById<View>(R.id.btnGuest).setOnClickListener {
            nav.navigate(R.id.action_login_to_discover)
        }
        view.findViewById<View>(R.id.tvCreateAccount).setOnClickListener {
            nav.navigate(R.id.action_login_to_register)
        }
    }
}