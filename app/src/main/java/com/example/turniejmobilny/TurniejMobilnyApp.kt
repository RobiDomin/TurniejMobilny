package com.example.turniejmobilny

import android.app.Application

open class TurniejMobilnyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = createContainer()
        container.themePreferences.applySavedTheme()
    }

    protected open fun createContainer(): AppContainer = AppContainer(this)
}
