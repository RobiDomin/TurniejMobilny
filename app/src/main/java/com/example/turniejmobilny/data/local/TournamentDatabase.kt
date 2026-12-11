package com.example.turniejmobilny.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.turniejmobilny.data.local.dao.MatchDao
import com.example.turniejmobilny.data.local.dao.TeamDao
import com.example.turniejmobilny.data.local.dao.TournamentDao
import com.example.turniejmobilny.data.local.entity.MatchEntity
import com.example.turniejmobilny.data.local.entity.TeamEntity
import com.example.turniejmobilny.data.local.entity.TournamentEntity

@Database(
    entities = [
        TournamentEntity::class,
        TeamEntity::class,
        MatchEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class TournamentDatabase : RoomDatabase() {
    abstract fun tournamentDao(): TournamentDao
    abstract fun teamDao(): TeamDao
    abstract fun matchDao(): MatchDao

    companion object {
        const val DATABASE_NAME = "turniej_mobilny.db"

        @Volatile
        private var instance: TournamentDatabase? = null

        fun getInstance(context: Context): TournamentDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TournamentDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
        }
    }
}
