package com.example.turniejmobilny.ui.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.Team
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TeamUiItem(
    val team: Team,
    val totalMatches: Int,
    val playedMatches: Int
)

data class TeamsUiState(
    val isLoading: Boolean = true,
    val hasTournament: Boolean = false,
    val teams: List<TeamUiItem> = emptyList()
)

sealed class TeamsEvent {
    data class ShowMessage(val message: String) : TeamsEvent()
    data class ConfirmDelete(val team: Team, val matchCount: Int) : TeamsEvent()
}

class TeamsViewModel(
    private val repository: TournamentRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<TeamsEvent>()
    val events: SharedFlow<TeamsEvent> = _events.asSharedFlow()

    val uiState: StateFlow<TeamsUiState> = combine(
        repository.observeTournament(),
        repository.observeTeams(),
        repository.observeMatchesWithTeams()
    ) { tournament, teams, matches ->
        val items = teams.map { team ->
            val teamMatches = matches.filter {
                it.match.homeTeamId == team.id || it.match.awayTeamId == team.id
            }
            TeamUiItem(
                team = team,
                totalMatches = teamMatches.size,
                playedMatches = teamMatches.count { it.match.status == MatchStatus.PLAYED }
            )
        }
        TeamsUiState(
            isLoading = false,
            hasTournament = tournament != null,
            teams = items
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TeamsUiState()
    )

    fun addTeam(name: String, onCompleted: (OperationResult<Team>) -> Unit) {
        viewModelScope.launch {
            val result = repository.addTeam(name)
            onCompleted(result)
            if (result is OperationResult.Success) {
                _events.emit(TeamsEvent.ShowMessage("Dodano drużynę „${result.data.name}”."))
            }
        }
    }

    fun updateTeam(teamId: Long, name: String, onCompleted: (OperationResult<Team>) -> Unit) {
        viewModelScope.launch {
            val result = repository.updateTeam(teamId, name)
            onCompleted(result)
            if (result is OperationResult.Success) {
                _events.emit(TeamsEvent.ShowMessage("Zaktualizowano drużynę „${result.data.name}”."))
            }
        }
    }

    fun requestDeleteTeam(team: Team) {
        viewModelScope.launch {
            val matchCount = repository.getMatchCountForTeam(team.id)
            _events.emit(TeamsEvent.ConfirmDelete(team, matchCount))
        }
    }

    fun confirmDeleteTeam(team: Team) {
        viewModelScope.launch {
            when (val result = repository.deleteTeam(team.id)) {
                is OperationResult.Success ->
                    _events.emit(TeamsEvent.ShowMessage("Usunięto drużynę „${team.name}”."))
                is OperationResult.Error ->
                    _events.emit(TeamsEvent.ShowMessage(result.message))
            }
        }
    }
}
