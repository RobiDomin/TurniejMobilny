package com.example.turniejmobilny.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.turniejmobilny.data.local.entity.MatchEntity
import com.example.turniejmobilny.domain.model.MatchStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId ORDER BY startTimeEpochMillis ASC, id ASC")
    fun observeMatchesForTournament(tournamentId: Long): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId LIMIT 1")
    fun observeMatchById(matchId: Long): Flow<MatchEntity?>

    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId ORDER BY startTimeEpochMillis ASC, id ASC")
    suspend fun getMatchesForTournament(tournamentId: Long): List<MatchEntity>

    @Query("SELECT * FROM matches WHERE id = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: Long): MatchEntity?

    @Query("SELECT COUNT(*) FROM matches WHERE homeTeamId = :teamId OR awayTeamId = :teamId")
    suspend fun countMatchesForTeam(teamId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(match: MatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(matches: List<MatchEntity>): List<Long>

    @Update
    suspend fun update(match: MatchEntity)

    @Query("UPDATE matches SET status = :status, homeScore = :homeScore, awayScore = :awayScore WHERE id = :matchId")
    suspend fun updateMatchResult(
        matchId: Long,
        status: MatchStatus,
        homeScore: Int?,
        awayScore: Int?
    )

    @Query("DELETE FROM matches WHERE id = :matchId")
    suspend fun deleteById(matchId: Long)

    @Query("DELETE FROM matches")
    suspend fun deleteAll()
}
