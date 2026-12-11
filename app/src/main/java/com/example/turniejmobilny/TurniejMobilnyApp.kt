package com.example.turniejmobilny

import android.app.Application

class TurniejMobilnyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.themePreferences.applySavedTheme()
    }
}
