package com.example.gamevault

import android.app.Application
import com.google.firebase.auth.FirebaseAuth

class GameVaultApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Apply the saved light/dark choice before any screen is drawn.
        ThemeManager.apply(this)

        // Whenever an account is signed in (login, registration or app start),
        // bring its vault down from Firestore.
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            if (auth.currentUser != null) VaultSync.pull(this)
        }
    }
}
