package com.example.turniejmobilny

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.runner.AndroidJUnitRunner
import com.example.turniejmobilny.data.local.TournamentDatabase

class AuditTestRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, TestApplication::class.java.name, context)
}

class TestApplication : TurniejMobilnyApp() {
    override fun createContainer() = AppContainer(this) {
        Room.inMemoryDatabaseBuilder(this, TournamentDatabase::class.java).build()
    }
}
