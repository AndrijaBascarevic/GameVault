package com.example.gamevault

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

class SplashFragment : Fragment(R.layout.fragment_splash) {

    private val handler = Handler(Looper.getMainLooper())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        handler.postDelayed({
            // Already signed in from a previous session: skip the login screen.
            val action = if (FirebaseAuth.getInstance().currentUser != null) {
                R.id.action_splash_to_discover
            } else {
                R.id.action_splash_to_login
            }
            findNavController().navigate(action)
        }, 2000)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
    }
}
