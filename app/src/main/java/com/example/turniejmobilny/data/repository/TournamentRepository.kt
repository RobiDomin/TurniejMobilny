package com.example.turniejmobilny.data.repository

import com.example.turniejmobilny.backup.TournamentBackup
import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.StandingsRow
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.Tournament
import kotlinx.coroutines.flow.Flow

interface TournamentRepository {
    fun observeTournament(): Flow<Tournament?>
    fun observeTeams(): Flow<List<Team>>
    fun observeMatchesWithTeams(): Flow<List<MatchWithTeams>>
    fun observeMatchWithTeams(matchId: Long): Flow<MatchWithTeams?>
    fun observeStandings(): Flow<List<StandingsRow>>

    suspend fun createTournament(
        name: String,
        discipline: String,
        dateIso: String,
        matchDurationMinutes: Int = Tournament.DEFAULT_MATCH_DURATION_MINUTES
    ): OperationResult<Tournament>

    suspend fun updateTournament(
        name: String,
        discipline: String,
        dateIso: String,
        matchDurationMinutes: Int
    ): OperationResult<Tournament>

    suspend fun addTeam(name: String): OperationResult<Team>
    suspend fun updateTeam(teamId: Long, name: String): OperationResult<Team>
    suspend fun getMatchCountForTeam(teamId: Long): Int
    suspend fun deleteTeam(teamId: Long, expectedMatchCount: Int? = null): OperationResult<Unit>

    suspend fun addMatch(
        homeTeamId: Long,
        awayTeamId: Long,
        startTimeEpochMillis: Long,
        pitch: String
    ): OperationResult<Match>

    suspend fun updateMatchMetadata(
        matchId: Long,
        homeTeamId: Long,
        awayTeamId: Long,
        startTimeEpochMillis: Long,
        pitch: String
    ): OperationResult<Match>

    suspend fun updateMatchResult(
        matchId: Long,
        status: MatchStatus,
        homeScore: Int?,
        awayScore: Int?
    ): OperationResult<Unit>

    suspend fun deleteMatch(matchId: Long): OperationResult<Unit>

    suspend fun exportBackupJson(): OperationResult<String>
    suspend fun validateBackupJson(json: String): OperationResult<TournamentBackup>
    suspend fun importBackup(backup: TournamentBackup): OperationResult<Unit>
    suspend fun loadDemoData(replaceExisting: Boolean = false): OperationResult<Unit>
}
