package com.example.turniejmobilny.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.turniejmobilny.data.local.entity.TournamentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY id ASC LIMIT 1")
    fun observeActiveTournament(): Flow<TournamentEntity?>

    @Query("SELECT * FROM tournaments ORDER BY id ASC LIMIT 1")
    suspend fun getActiveTournament(): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(tournament: TournamentEntity): Long

    @Update
    suspend fun update(tournament: TournamentEntity)

    @Query("DELETE FROM tournaments")
    suspend fun deleteAll()
}
