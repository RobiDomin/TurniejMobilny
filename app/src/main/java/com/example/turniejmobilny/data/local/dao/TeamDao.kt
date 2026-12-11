package com.example.turniejmobilny.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.turniejmobilny.data.local.entity.TeamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams WHERE tournamentId = :tournamentId ORDER BY name COLLATE NOCASE ASC, id ASC")
    fun observeTeamsForTournament(tournamentId: Long): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams WHERE tournamentId = :tournamentId ORDER BY name COLLATE NOCASE ASC, id ASC")
    suspend fun getTeamsForTournament(tournamentId: Long): List<TeamEntity>

    @Query("SELECT * FROM teams WHERE id = :teamId LIMIT 1")
    suspend fun getTeamById(teamId: Long): TeamEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(team: TeamEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(teams: List<TeamEntity>): List<Long>

    @Update
    suspend fun update(team: TeamEntity)

    @Query("DELETE FROM teams WHERE id = :teamId")
    suspend fun deleteById(teamId: Long)

    @Query("DELETE FROM teams")
    suspend fun deleteAll()
}
