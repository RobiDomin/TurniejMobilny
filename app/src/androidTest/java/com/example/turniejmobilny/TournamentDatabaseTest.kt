package com.example.turniejmobilny

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.turniejmobilny.backup.BackupMatch
import com.example.turniejmobilny.backup.BackupTeam
import com.example.turniejmobilny.backup.BackupTournament
import com.example.turniejmobilny.backup.TournamentBackup
import com.example.turniejmobilny.data.local.TournamentDatabase
import com.example.turniejmobilny.data.repository.TournamentRepositoryImpl
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.OperationResult
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class TournamentDatabaseTest {

    private lateinit var database: TournamentDatabase
    private lateinit var repository: TournamentRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TournamentDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TournamentRepositoryImpl(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun cascadeDeleteTeamRemovesItsMatchesAndRecalculatesStandings() = runBlocking {
        val created = repository.createTournament("Liga Lokalna", "Piłka nożna", "2026-07-01", 60)
        assertTrue(created is OperationResult.Success)

        val t1 = (repository.addTeam("FC Tychy") as OperationResult.Success).data
        val t2 = (repository.addTeam("Silesia FC") as OperationResult.Success).data
        val t3 = (repository.addTeam("Orły") as OperationResult.Success).data

        val m1 = (repository.addMatch(t1.id, t2.id, 1_780_000_000_000L, "Boisko A") as OperationResult.Success).data
        val m2 = (repository.addMatch(t2.id, t3.id, 1_780_003_600_000L, "Boisko A") as OperationResult.Success).data

        assertTrue(repository.updateMatchResult(m1.id, MatchStatus.PLAYED, 3, 1) is OperationResult.Success)
        assertTrue(repository.updateMatchResult(m2.id, MatchStatus.PLAYED, 2, 0) is OperationResult.Success)

        assertEquals(2, repository.getMatchCountForTeam(t2.id))
        assertEquals(3L, repository.observeStandings().first().first { it.teamId == t2.id }.points)

        assertTrue(repository.deleteTeam(t1.id) is OperationResult.Success)

        val remainingTeams = repository.observeTeams().first()
        val remainingMatches = repository.observeMatchesWithTeams().first()
        val standings = repository.observeStandings().first()

        assertEquals(2, remainingTeams.size)
        assertEquals(1, remainingMatches.size)
        assertEquals(m2.id, remainingMatches[0].match.id)
        assertEquals(3L, standings.first { it.teamId == t2.id }.points)
        assertEquals(0L, standings.first { it.teamId == t3.id }.points)
    }

    @Test
    fun atomicResultUpdateRejectsNegativeScoreAndAllowsRevertToScheduled() = runBlocking {
        repository.createTournament("Turniej", "Piłka nożna", "2026-07-01", 60)
        val t1 = (repository.addTeam("A") as OperationResult.Success).data
        val t2 = (repository.addTeam("B") as OperationResult.Success).data
        val m = (repository.addMatch(t1.id, t2.id, 1_780_000_000_000L, "Boisko A") as OperationResult.Success).data

        val negative = repository.updateMatchResult(m.id, MatchStatus.PLAYED, -1, 2)
        assertTrue(negative is OperationResult.Error)

        assertTrue(repository.updateMatchResult(m.id, MatchStatus.PLAYED, 2, 2) is OperationResult.Success)
        val played = repository.observeMatchWithTeams(m.id).first()?.match
        assertNotNull(played)
        assertEquals(MatchStatus.PLAYED, played?.status)
        assertEquals(2, played?.homeScore)

        assertTrue(repository.updateMatchResult(m.id, MatchStatus.SCHEDULED, null, null) is OperationResult.Success)
        val reverted = repository.observeMatchWithTeams(m.id).first()?.match
        assertEquals(MatchStatus.SCHEDULED, reverted?.status)
        assertEquals(null, reverted?.homeScore)
        assertEquals(null, reverted?.awayScore)
    }

    @Test
    fun durationIncreaseBlockedWhenScheduleWouldOverlapAndFailedImportPreservesData() = runBlocking {
        assertTrue(repository.loadDemoData() is OperationResult.Success)

        val conflictDuration = repository.updateTournament("Puchar Miasta", "Piłka nożna", "2026-07-01", 90)
        assertTrue(conflictDuration is OperationResult.Error)
        assertEquals(60, repository.observeTournament().first()?.matchDurationMinutes)

        val invalidImport = repository.validateBackupJson("{not valid json")
        assertTrue(invalidImport is OperationResult.Error)
        assertEquals("Puchar Miasta", repository.observeTournament().first()?.name)
        assertEquals(4, repository.observeTeams().first().size)
        assertEquals(6, repository.observeMatchesWithTeams().first().size)

        val exported = repository.exportBackupJson()
        assertTrue(exported is OperationResult.Success)
        val parsed = repository.validateBackupJson((exported as OperationResult.Success).data)
        assertTrue(parsed is OperationResult.Success)
        assertTrue(repository.importBackup((parsed as OperationResult.Success).data) is OperationResult.Success)
        assertEquals(4, repository.observeTeams().first().size)
    }

    @Test
    fun keepsOldTournamentIfDatabaseWriteFailsDuringImport() = runBlocking {
        assertTrue(repository.loadDemoData() is OperationResult.Success)
        val original = repository.observeTournament().first()
        val teams = repository.observeTeams().first()
        val matches = repository.observeMatchesWithTeams().first()
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER reject_match BEFORE INSERT ON matches " +
                "BEGIN SELECT RAISE(ABORT, 'test rollback'); END"
        )

        val backup = backupWithMatch(1L, 2L, 3L)
        assertTrue(repository.importBackup(backup) is OperationResult.Error)
        assertEquals(original, repository.observeTournament().first())
        assertEquals(teams, repository.observeTeams().first())
        assertEquals(matches, repository.observeMatchesWithTeams().first())
    }

    @Test
    fun remapsImportedIdsAndNeverReusesOldMatchIdWhenReplacingTournament() = runBlocking {
        assertTrue(repository.loadDemoData() is OperationResult.Success)
        val oldMatch = repository.observeMatchesWithTeams().first().first().match
        assertTrue(repository.loadDemoData() is OperationResult.Error)
        assertTrue(repository.loadDemoData(replaceExisting = true) is OperationResult.Success)
        assertNull(repository.observeMatchWithTeams(oldMatch.id).first())

        val backup = backupWithMatch(Long.MAX_VALUE, 2L, Long.MAX_VALUE)
        assertTrue(repository.importBackup(backup) is OperationResult.Success)
        val imported = repository.observeMatchesWithTeams().first().single()
        assertEquals("Pierwsza", imported.homeTeamName)
        assertEquals("Druga", imported.awayTeamName)
        assertTrue(repository.updateMatchResult(oldMatch.id, MatchStatus.PLAYED, 1, 0) is OperationResult.Error)
        val newTeam = (repository.addTeam("Trzecia") as OperationResult.Success).data
        assertTrue(repository.addMatch(newTeam.id, imported.match.homeTeamId, 1_780_007_200_000L, "B") is OperationResult.Success)
    }

    @Test
    fun rejectsReassigningPlayedScoreAndRejectsScoresOnScheduledMatch() = runBlocking {
        assertTrue(repository.loadDemoData() is OperationResult.Success)
        val original = repository.observeMatchesWithTeams().first().first().match
        assertEquals(MatchStatus.PLAYED, original.status)
        val edit = repository.updateMatchMetadata(
            original.id, original.awayTeamId, original.homeTeamId, original.startTimeEpochMillis, original.pitch
        )
        assertTrue(edit is OperationResult.Error)
        assertTrue(repository.updateMatchResult(original.id, MatchStatus.SCHEDULED, 1, 0) is OperationResult.Error)
        assertEquals(original, repository.observeMatchWithTeams(original.id).first()?.match)
        assertTrue(repository.updateMatchResult(original.id, MatchStatus.SCHEDULED, null, null) is OperationResult.Success)
        assertTrue(repository.updateMatchMetadata(
            original.id, original.awayTeamId, original.homeTeamId, original.startTimeEpochMillis, original.pitch
        ) is OperationResult.Success)
    }

    @Test
    fun serializesConcurrentTeamAndMatchChecks() = runBlocking {
        repository.createTournament("Liga", "Piłka nożna", "2026-07-01")
        val firstName = async { repository.addTeam("Orły") }
        val duplicateName = async { repository.addTeam(" ORŁY ") }
        assertEquals(1, listOf(firstName.await(), duplicateName.await()).count { it is OperationResult.Success })

        val first = repository.observeTeams().first().single()
        val second = (repository.addTeam("United") as OperationResult.Success).data
        val a = async { repository.addMatch(first.id, second.id, 1_780_000_000_000L, "A") }
        val b = async { repository.addMatch(second.id, first.id, 1_780_004_000_000L, "B") }
        val matches = listOf(a.await(), b.await())
        assertEquals(1, matches.count { it is OperationResult.Success })
        val match = repository.observeMatchesWithTeams().first().single().match
        assertTrue(repository.deleteTeam(first.id, expectedMatchCount = 0) is OperationResult.Error)
        assertTrue(repository.updateMatchResult(match.id, MatchStatus.PLAYED, 2, 1) is OperationResult.Success)
        assertTrue(repository.deleteMatch(match.id) is OperationResult.Success)
        assertTrue(repository.observeStandings().first().all { it.played == 0 && it.points == 0L })
    }

    @Test
    fun keepsTournamentMatchesAndResultsWhenReopeningOnDiskDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "audit-${UUID.randomUUID()}.db"
        try {
            val fileDb = Room.databaseBuilder(context, TournamentDatabase::class.java, name).build()
            try {
                assertTrue(TournamentRepositoryImpl(fileDb).loadDemoData() is OperationResult.Success)
            } finally {
                fileDb.close()
            }
            val reopened = Room.databaseBuilder(context, TournamentDatabase::class.java, name).build()
            try {
                val stored = TournamentRepositoryImpl(reopened)
                assertEquals("Puchar Miasta", stored.observeTournament().first()?.name)
                assertEquals(4, stored.observeTeams().first().size)
                assertEquals(6, stored.observeMatchesWithTeams().first().size)
                assertEquals(6L, stored.observeStandings().first().first().points)
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }

    private fun backupWithMatch(homeId: Long, awayId: Long, matchId: Long) = TournamentBackup(
        exportedAt = "2026-07-01T10:00:00Z",
        tournament = BackupTournament("Import", "Piłka nożna", "2026-07-01", 60),
        teams = listOf(BackupTeam(homeId, "Pierwsza"), BackupTeam(awayId, "Druga")),
        matches = listOf(BackupMatch(matchId, homeId, awayId, 1_780_000_000_000L, "A", MatchStatus.SCHEDULED))
    )
}
