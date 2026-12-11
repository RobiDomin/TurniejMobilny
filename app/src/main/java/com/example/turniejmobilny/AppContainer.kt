package com.example.turniejmobilny

import android.content.Context
import com.example.turniejmobilny.data.local.TournamentDatabase
import com.example.turniejmobilny.data.preferences.ThemePreferences
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.data.repository.TournamentRepositoryImpl
import com.example.turniejmobilny.domain.standings.StandingsCalculator

class AppContainer(
    context: Context,
    databaseFactory: () -> TournamentDatabase = { TournamentDatabase.getInstance(context.applicationContext) }
) {
    private val appContext = context.applicationContext

    val database: TournamentDatabase by lazy(databaseFactory)

    val themePreferences: ThemePreferences by lazy {
        ThemePreferences(appContext)
    }

    val standingsCalculator: StandingsCalculator by lazy {
        StandingsCalculator()
    }

    val tournamentRepository: TournamentRepository by lazy {
        TournamentRepositoryImpl(
            database = database,
            standingsCalculator = standingsCalculator
        )
    }
}
