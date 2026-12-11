package com.example.turniejmobilny

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.turniejmobilny.data.local.TournamentDatabase
import com.example.turniejmobilny.data.repository.TournamentRepositoryImpl
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.OperationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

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
        assertEquals(3, repository.observeStandings().first().first { it.teamId == t2.id }.points)

        assertTrue(repository.deleteTeam(t1.id) is OperationResult.Success)

        val remainingTeams = repository.observeTeams().first()
        val remainingMatches = repository.observeMatchesWithTeams().first()
        val standings = repository.observeStandings().first()

        assertEquals(2, remainingTeams.size)
        assertEquals(1, remainingMatches.size)
        assertEquals(m2.id, remainingMatches[0].match.id)
        assertEquals(3, standings.first { it.teamId == t2.id }.points)
        assertEquals(0, standings.first { it.teamId == t3.id }.points)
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
}
