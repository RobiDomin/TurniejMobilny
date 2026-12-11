package com.example.turniejmobilny.backup

import com.example.turniejmobilny.domain.model.MatchStatus

data class TournamentBackup(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAt: String,
    val tournament: BackupTournament,
    val teams: List<BackupTeam>,
    val matches: List<BackupMatch>
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

data class BackupTournament(
    val name: String,
    val discipline: String,
    val dateIso: String,
    val matchDurationMinutes: Int
)

data class BackupTeam(
    val id: Long,
    val name: String
)

data class BackupMatch(
    val id: Long,
    val homeTeamId: Long,
    val awayTeamId: Long,
    val startTimeEpochMillis: Long,
    val pitch: String,
    val status: MatchStatus,
    val homeScore: Int? = null,
    val awayScore: Int? = null
)
