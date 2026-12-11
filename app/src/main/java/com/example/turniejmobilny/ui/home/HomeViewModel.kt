package com.example.turniejmobilny.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.StandingsRow
import com.example.turniejmobilny.domain.model.Tournament
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val tournament: Tournament? = null,
    val teamCount: Int = 0,
    val matchCount: Int = 0,
    val playedMatchCount: Int = 0,
    val nextMatch: MatchWithTeams? = null,
    val standingsPreview: List<StandingsRow> = emptyList()
)

sealed class HomeEvent {
    data class ShowMessage(val message: String) : HomeEvent()
}

class HomeViewModel(
    private val repository: TournamentRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeTournament(),
        repository.observeTeams(),
        repository.observeMatchesWithTeams(),
        repository.observeStandings()
    ) { tournament, teams, matches, standings ->
        val playedCount = matches.count { it.match.status == MatchStatus.PLAYED }
        val nextScheduled = matches.firstOrNull { it.match.status == MatchStatus.SCHEDULED }
        HomeUiState(
            isLoading = false,
            tournament = tournament,
            teamCount = teams.size,
            matchCount = matches.size,
            playedMatchCount = playedCount,
            nextMatch = nextScheduled,
            standingsPreview = standings.take(4)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState()
    )

    fun createTournament(
        name: String,
        discipline: String,
        dateIso: String,
        durationMinutes: Int,
        onCompleted: (OperationResult<Tournament>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.createTournament(
                name = name,
                discipline = discipline,
                dateIso = dateIso,
                matchDurationMinutes = durationMinutes
            )
            onCompleted(result)
            if (result is OperationResult.Success) {
                _events.emit(HomeEvent.ShowMessage("Utworzono turniej „${result.data.name}”."))
            }
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            when (val result = repository.loadDemoData()) {
                is OperationResult.Success ->
                    _events.emit(HomeEvent.ShowMessage("Wczytano dane demonstracyjne „Puchar Miasta”."))
                is OperationResult.Error ->
                    _events.emit(HomeEvent.ShowMessage(result.message))
            }
        }
    }
}
