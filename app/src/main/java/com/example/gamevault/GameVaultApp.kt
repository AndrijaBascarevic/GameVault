package com.example.gamevault

import android.app.Application

class GameVaultApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Apply the saved light/dark choice before any screen is drawn.
        ThemeManager.apply(this)
    }
}
