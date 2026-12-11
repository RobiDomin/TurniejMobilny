package com.example.turniejmobilny.data.repository

import android.database.sqlite.SQLiteException
import androidx.room.withTransaction
import com.example.turniejmobilny.backup.BackupJsonSerializer
import com.example.turniejmobilny.backup.BackupMatch
import com.example.turniejmobilny.backup.BackupParseResult
import com.example.turniejmobilny.backup.BackupTeam
import com.example.turniejmobilny.backup.BackupTournament
import com.example.turniejmobilny.backup.BackupValidator
import com.example.turniejmobilny.backup.TournamentBackup
import com.example.turniejmobilny.data.demo.DemoDataFactory
import com.example.turniejmobilny.data.local.TournamentDatabase
import com.example.turniejmobilny.data.local.toDomain
import com.example.turniejmobilny.data.local.toEntity
import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.StandingsRow
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.domain.model.Tournament
import com.example.turniejmobilny.domain.model.ValidationResult
import com.example.turniejmobilny.domain.standings.StandingsCalculator
import com.example.turniejmobilny.domain.validation.MatchValidator
import com.example.turniejmobilny.domain.validation.TeamValidator
import com.example.turniejmobilny.domain.validation.TournamentValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TournamentRepositoryImpl(
    private val database: TournamentDatabase,
    private val standingsCalculator: StandingsCalculator = StandingsCalculator()
) : TournamentRepository {

    private val tournamentDao = database.tournamentDao()
    private val teamDao = database.teamDao()
    private val matchDao = database.matchDao()

    override fun observeTournament(): Flow<Tournament?> =
        tournamentDao.observeActiveTournament().map { it?.toDomain() }

    override fun observeTeams(): Flow<List<Team>> =
        tournamentDao.observeActiveTournament().flatMapLatest { tournament ->
            if (tournament == null) {
                flowOf(emptyList())
            } else {
                teamDao.observeTeamsForTournament(tournament.id).map { list ->
                    list.map { it.toDomain() }
                }
            }
        }

    override fun observeMatchesWithTeams(): Flow<List<MatchWithTeams>> =
        tournamentDao.observeActiveTournament().flatMapLatest { tournament ->
            if (tournament == null) {
                flowOf(emptyList())
            } else {
                combine(
                    teamDao.observeTeamsForTournament(tournament.id),
                    matchDao.observeMatchesForTournament(tournament.id)
                ) { teamEntities, matchEntities ->
                    val teamNameById = teamEntities.associate { it.id to it.name }
                    matchEntities.map { entity ->
                        val match = entity.toDomain()
                        MatchWithTeams(
                            match = match,
                            homeTeamName = teamNameById[match.homeTeamId] ?: "Nieznana drużyna",
                            awayTeamName = teamNameById[match.awayTeamId] ?: "Nieznana drużyna"
                        )
                    }
                }
            }
        }

    override fun observeMatchWithTeams(matchId: Long): Flow<MatchWithTeams?> =
        combine(
            matchDao.observeMatchById(matchId),
            observeTeams()
        ) { matchEntity, teams ->
            val match = matchEntity?.toDomain() ?: return@combine null
            val teamNameById = teams.associate { it.id to it.name }
            MatchWithTeams(
                match = match,
                homeTeamName = teamNameById[match.homeTeamId] ?: "Nieznana drużyna",
                awayTeamName = teamNameById[match.awayTeamId] ?: "Nieznana drużyna"
            )
        }

    override fun observeStandings(): Flow<List<StandingsRow>> =
        tournamentDao.observeActiveTournament().flatMapLatest { tournament ->
            if (tournament == null) {
                flowOf(emptyList())
            } else {
                combine(
                    teamDao.observeTeamsForTournament(tournament.id),
                    matchDao.observeMatchesForTournament(tournament.id)
                ) { teamEntities, matchEntities ->
                    standingsCalculator.calculate(
                        teams = teamEntities.map { it.toDomain() },
                        matches = matchEntities.map { it.toDomain() }
                    )
                }
            }
        }.flowOn(Dispatchers.Default)

    override suspend fun createTournament(
        name: String,
        discipline: String,
        dateIso: String,
        matchDurationMinutes: Int
    ): OperationResult<Tournament> = withContext(Dispatchers.IO) {
        val validation = TournamentValidator.validate(name, discipline, dateIso, matchDurationMinutes)
        if (validation is ValidationResult.Invalid) {
            return@withContext OperationResult.Error(validation.message)
        }

        writeChange {
            if (tournamentDao.getActiveTournament() != null) {
                return@writeChange OperationResult.Error(
                    "Turniej jest już utworzony. Możesz edytować jego dane w Ustawieniach."
                )
            }
            val candidate = Tournament(
                id = 0L,
                name = name.trim(),
                discipline = discipline.trim(),
                dateIso = dateIso.trim(),
                matchDurationMinutes = matchDurationMinutes
            )
            val newId = tournamentDao.insert(candidate.toEntity())
            OperationResult.Success(candidate.copy(id = newId))
        }
    }

    override suspend fun updateTournament(
        name: String,
        discipline: String,
        dateIso: String,
        matchDurationMinutes: Int
    ): OperationResult<Tournament> = withContext(Dispatchers.IO) {
        val validation = TournamentValidator.validate(name, discipline, dateIso, matchDurationMinutes)
        if (validation is ValidationResult.Invalid) {
            return@withContext OperationResult.Error(validation.message)
        }

        writeChange {
            val current = tournamentDao.getActiveTournament()
                ?: return@writeChange OperationResult.Error("Najpierw utwórz turniej.")

            if (current.matchDurationMinutes != matchDurationMinutes) {
                val teams = teamDao.getTeamsForTournament(current.id).map { it.toDomain() }
                val matches = matchDao.getMatchesForTournament(current.id).map { it.toDomain() }
                val scheduleValidation = MatchValidator.validateEntireSchedule(
                    teams = teams,
                    matches = matches,
                    matchDurationMinutes = matchDurationMinutes
                )
                if (scheduleValidation is ValidationResult.Invalid) {
                    return@writeChange OperationResult.Error(
                        "Nie można zmienić czasu trwania meczu na $matchDurationMinutes min: ${scheduleValidation.message}"
                    )
                }
            }

            val updated = Tournament(
                id = current.id,
                name = name.trim(),
                discipline = discipline.trim(),
                dateIso = dateIso.trim(),
                matchDurationMinutes = matchDurationMinutes
            )
            tournamentDao.update(updated.toEntity())
            OperationResult.Success(updated)
        }
    }

    override suspend fun addTeam(name: String): OperationResult<Team> = withContext(Dispatchers.IO) {
        writeChange {
            val tournament = tournamentDao.getActiveTournament()
                ?: return@writeChange OperationResult.Error("Najpierw utwórz turniej.")

            val existingTeams = teamDao.getTeamsForTournament(tournament.id).map { it.toDomain() }
            val validation = TeamValidator.validate(name = name, existingTeams = existingTeams)
            if (validation is ValidationResult.Invalid) {
                return@writeChange OperationResult.Error(validation.message)
            }

            val team = Team(id = 0L, tournamentId = tournament.id, name = name.trim())
            val newId = teamDao.insert(team.toEntity())
            OperationResult.Success(team.copy(id = newId))
        }
    }

    override suspend fun updateTeam(teamId: Long, name: String): OperationResult<Team> =
        withContext(Dispatchers.IO) {
            writeChange {
                val existing = teamDao.getTeamById(teamId)
                    ?: return@writeChange OperationResult.Error("Nie znaleziono drużyny.")

                val tournamentTeams = teamDao.getTeamsForTournament(existing.tournamentId)
                    .map { it.toDomain() }
                val validation = TeamValidator.validate(
                    name = name,
                    existingTeams = tournamentTeams,
                    excludeTeamId = teamId
                )
                if (validation is ValidationResult.Invalid) {
                    return@writeChange OperationResult.Error(validation.message)
                }

                val updated = Team(
                    id = existing.id,
                    tournamentId = existing.tournamentId,
                    name = name.trim()
                )
                teamDao.update(updated.toEntity())
                OperationResult.Success(updated)
            }
        }

    override suspend fun getMatchCountForTeam(teamId: Long): Int = withContext(Dispatchers.IO) {
        matchDao.countMatchesForTeam(teamId)
    }

    override suspend fun deleteTeam(teamId: Long, expectedMatchCount: Int?): OperationResult<Unit> = withContext(Dispatchers.IO) {
        writeChange {
            if (teamDao.getTeamById(teamId) == null) {
                return@writeChange OperationResult.Error("Nie znaleziono drużyny do usunięcia.")
            }
            if (expectedMatchCount != null && matchDao.countMatchesForTeam(teamId) != expectedMatchCount) {
                return@writeChange OperationResult.Error("Liczba meczów drużyny się zmieniła. Potwierdź usunięcie ponownie.")
            }
            teamDao.deleteById(teamId)
            OperationResult.Success(Unit)
        }
    }

    override suspend fun addMatch(
        homeTeamId: Long,
        awayTeamId: Long,
        startTimeEpochMillis: Long,
        pitch: String
    ): OperationResult<Match> = withContext(Dispatchers.IO) {
        writeChange {
            val tournament = tournamentDao.getActiveTournament()
                ?: return@writeChange OperationResult.Error("Najpierw utwórz turniej.")

            val teams = teamDao.getTeamsForTournament(tournament.id).map { it.toDomain() }
            val existingMatches = matchDao.getMatchesForTournament(tournament.id).map { it.toDomain() }
            val candidate = Match(
                id = 0L,
                tournamentId = tournament.id,
                homeTeamId = homeTeamId,
                awayTeamId = awayTeamId,
                startTimeEpochMillis = startTimeEpochMillis,
                pitch = pitch.trim(),
                status = MatchStatus.SCHEDULED,
                homeScore = null,
                awayScore = null
            )

            val validation = MatchValidator.validateMatch(
                candidate = candidate,
                teams = teams,
                existingMatches = existingMatches,
                matchDurationMinutes = tournament.matchDurationMinutes
            )
            if (validation is ValidationResult.Invalid) {
                return@writeChange OperationResult.Error(validation.message)
            }

            val newId = matchDao.insert(candidate.toEntity())
            OperationResult.Success(candidate.copy(id = newId))
        }
    }

    override suspend fun updateMatchMetadata(
        matchId: Long,
        homeTeamId: Long,
        awayTeamId: Long,
        startTimeEpochMillis: Long,
        pitch: String
    ): OperationResult<Match> = withContext(Dispatchers.IO) {
        writeChange {
            val existing = matchDao.getMatchById(matchId)?.toDomain()
                ?: return@writeChange OperationResult.Error("Nie znaleziono meczu.")
            val tournament = tournamentDao.getActiveTournament()
                ?: return@writeChange OperationResult.Error("Nie znaleziono aktywnego turnieju.")

            if (existing.status == MatchStatus.PLAYED &&
                (existing.homeTeamId != homeTeamId || existing.awayTeamId != awayTeamId)
            ) {
                return@writeChange OperationResult.Error(
                    "Aby zmienić drużyny rozegranego meczu, najpierw cofnij jego status do zaplanowanego."
                )
            }

            val teams = teamDao.getTeamsForTournament(tournament.id).map { it.toDomain() }
            val allMatches = matchDao.getMatchesForTournament(tournament.id).map { it.toDomain() }

            val updated = existing.copy(
                homeTeamId = homeTeamId,
                awayTeamId = awayTeamId,
                startTimeEpochMillis = startTimeEpochMillis,
                pitch = pitch.trim()
            )
            val validation = MatchValidator.validateMatch(
                candidate = updated,
                teams = teams,
                existingMatches = allMatches,
                matchDurationMinutes = tournament.matchDurationMinutes,
                excludeMatchId = matchId
            )
            if (validation is ValidationResult.Invalid) {
                return@writeChange OperationResult.Error(validation.message)
            }

            matchDao.update(updated.toEntity())
            OperationResult.Success(updated)
        }
    }

    override suspend fun updateMatchResult(
        matchId: Long,
        status: MatchStatus,
        homeScore: Int?,
        awayScore: Int?
    ): OperationResult<Unit> = withContext(Dispatchers.IO) {
        writeChange {
            val existing = matchDao.getMatchById(matchId)?.toDomain()
                ?: return@writeChange OperationResult.Error("Nie znaleziono meczu.")


            val validation = MatchValidator.validateResultValues(
                homeTeamId = existing.homeTeamId,
                awayTeamId = existing.awayTeamId,
                status = status,
                homeScore = homeScore,
                awayScore = awayScore
            )
            if (validation is ValidationResult.Invalid) {
                return@writeChange OperationResult.Error(validation.message)
            }

            matchDao.updateMatchResult(
                matchId = matchId,
                status = status,
                homeScore = homeScore,
                awayScore = awayScore
            )
            OperationResult.Success(Unit)
        }
    }

    override suspend fun deleteMatch(matchId: Long): OperationResult<Unit> = withContext(Dispatchers.IO) {
        writeChange {
            if (matchDao.getMatchById(matchId) == null) {
                return@writeChange OperationResult.Error("Nie znaleziono meczu do usunięcia.")
            }
            matchDao.deleteById(matchId)
            OperationResult.Success(Unit)
        }
    }

    override suspend fun exportBackupJson(): OperationResult<String> = withContext(Dispatchers.IO) {
        try {
            val backup = database.withTransaction {
                val tournament = tournamentDao.getActiveTournament()?.toDomain()
                    ?: return@withTransaction null
                val teams = teamDao.getTeamsForTournament(tournament.id).map { it.toDomain() }
                val matches = matchDao.getMatchesForTournament(tournament.id).map { it.toDomain() }
                createBackup(tournament, teams, matches)
            } ?: return@withContext OperationResult.Error("Brak turnieju do wyeksportowania.")
            OperationResult.Success(BackupJsonSerializer.serialize(backup))
        } catch (_: SQLiteException) {
            OperationResult.Error("Nie udało się odczytać danych turnieju.")
        }
    }

    override suspend fun validateBackupJson(json: String): OperationResult<TournamentBackup> =
        withContext(Dispatchers.Default) {
            when (val parsed = BackupJsonSerializer.deserialize(json)) {
                is BackupParseResult.Error -> OperationResult.Error(parsed.message)
                is BackupParseResult.Success -> {
                    when (val validation = BackupValidator.validate(parsed.backup)) {
                        is ValidationResult.Invalid -> OperationResult.Error(validation.message)
                        ValidationResult.Valid -> OperationResult.Success(parsed.backup)
                    }
                }
            }
        }

    override suspend fun importBackup(backup: TournamentBackup): OperationResult<Unit> =
        withContext(Dispatchers.IO) {
            val validation = BackupValidator.validate(backup)
            if (validation is ValidationResult.Invalid) {
                return@withContext OperationResult.Error(validation.message)
            }
            replaceTournament(backup, replaceExisting = true)
        }

    override suspend fun loadDemoData(replaceExisting: Boolean): OperationResult<Unit> =
        withContext(Dispatchers.IO) {
            val dataset = DemoDataFactory.create()
            replaceTournament(createBackup(dataset.tournament, dataset.teams, dataset.matches), replaceExisting)
        }

    private suspend fun replaceTournament(
        backup: TournamentBackup,
        replaceExisting: Boolean
    ): OperationResult<Unit> = writeChange {
        if (!replaceExisting && tournamentDao.getActiveTournament() != null) {
            return@writeChange OperationResult.Error(
                "Turniej już istnieje. Dane demonstracyjne możesz wczytać w Ustawieniach po potwierdzeniu."
            )
        }

        tournamentDao.deleteAll()
        val tournamentId = tournamentDao.insert(
            Tournament(
                id = 0L,
                name = backup.tournament.name.trim(),
                discipline = backup.tournament.discipline.trim(),
                dateIso = backup.tournament.dateIso.trim(),
                matchDurationMinutes = backup.tournament.matchDurationMinutes
            ).toEntity()
        )

        val teams = backup.teams.sortedBy { it.id }
        val localTeamIds = teamDao.insertAll(teams.map {
            Team(id = 0L, tournamentId = tournamentId, name = it.name.trim()).toEntity()
        })
        val teamIdsByBackupId = teams.map { it.id }.zip(localTeamIds).toMap()
        matchDao.insertAll(backup.matches.sortedBy { it.id }.map {
            Match(
                id = 0L,
                tournamentId = tournamentId,
                homeTeamId = teamIdsByBackupId.getValue(it.homeTeamId),
                awayTeamId = teamIdsByBackupId.getValue(it.awayTeamId),
                startTimeEpochMillis = it.startTimeEpochMillis,
                pitch = it.pitch.trim(),
                status = it.status,
                homeScore = it.homeScore,
                awayScore = it.awayScore
            ).toEntity()
        })
        OperationResult.Success(Unit)
    }

    private fun createBackup(tournament: Tournament, teams: List<Team>, matches: List<Match>) =
        TournamentBackup(
            exportedAt = Instant.now().toString(),
            tournament = BackupTournament(
                name = tournament.name,
                discipline = tournament.discipline,
                dateIso = tournament.dateIso,
                matchDurationMinutes = tournament.matchDurationMinutes
            ),
            teams = teams.map { BackupTeam(it.id, it.name) },
            matches = matches.map {
                BackupMatch(
                    id = it.id,
                    homeTeamId = it.homeTeamId,
                    awayTeamId = it.awayTeamId,
                    startTimeEpochMillis = it.startTimeEpochMillis,
                    pitch = it.pitch,
                    status = it.status,
                    homeScore = it.homeScore,
                    awayScore = it.awayScore
                )
            }
        )

    private suspend fun <T> writeChange(block: suspend () -> OperationResult<T>): OperationResult<T> =
        try {
            database.withTransaction(block)
        } catch (_: SQLiteException) {
            OperationResult.Error("Nie udało się zapisać danych w bazie.")
        }
}
