package com.example.turniejmobilny.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.MatchFilter
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.util.ShareFormatter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val isLoading: Boolean = true,
    val hasTournament: Boolean = false,
    val teams: List<Team> = emptyList(),
    val filteredMatches: List<MatchWithTeams> = emptyList(),
    val totalMatchesCount: Int = 0,
    val statusFilter: MatchFilter = MatchFilter.ALL,
    val selectedTeamId: Long? = null
)

sealed class ScheduleEvent {
    data class ShowMessage(val message: String) : ScheduleEvent()
    data class ShareText(val subject: String, val text: String) : ScheduleEvent()
}

class ScheduleViewModel(
    private val repository: TournamentRepository
) : ViewModel() {

    private val statusFilterFlow = MutableStateFlow(MatchFilter.ALL)
    private val selectedTeamIdFlow = MutableStateFlow<Long?>(null)

    private val _events = MutableSharedFlow<ScheduleEvent>()
    val events: SharedFlow<ScheduleEvent> = _events.asSharedFlow()

    val uiState: StateFlow<ScheduleUiState> = combine(
        repository.observeTournament(),
        repository.observeTeams(),
        repository.observeMatchesWithTeams(),
        statusFilterFlow,
        selectedTeamIdFlow
    ) { tournament, teams, matches, statusFilter, selectedTeamId ->
        val validSelectedTeamId = selectedTeamId?.takeIf { id -> teams.any { it.id == id } }
        val filtered = matches.filter { item ->
            val matchesStatus = when (statusFilter) {
                MatchFilter.ALL -> true
                MatchFilter.SCHEDULED -> item.match.status == MatchStatus.SCHEDULED
                MatchFilter.PLAYED -> item.match.status == MatchStatus.PLAYED
            }
            val matchesTeam = validSelectedTeamId == null ||
                item.match.homeTeamId == validSelectedTeamId ||
                item.match.awayTeamId == validSelectedTeamId
            matchesStatus && matchesTeam
        }
        ScheduleUiState(
            isLoading = false,
            hasTournament = tournament != null,
            teams = teams,
            filteredMatches = filtered,
            totalMatchesCount = matches.size,
            statusFilter = statusFilter,
            selectedTeamId = validSelectedTeamId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ScheduleUiState()
    )

    fun setStatusFilter(filter: MatchFilter) {
        statusFilterFlow.value = filter
    }

    fun setTeamFilter(teamId: Long?) {
        selectedTeamIdFlow.value = teamId
    }

    fun shareSchedule() {
        viewModelScope.launch {
            val tournament = repository.observeTournament().first()
            if (tournament == null) {
                _events.emit(ScheduleEvent.ShowMessage("Brak aktywnego turnieju do udostępnienia."))
                return@launch
            }
            val matches = repository.observeMatchesWithTeams().first()
            val text = ShareFormatter.formatScheduleText(tournament, matches)
            _events.emit(ScheduleEvent.ShareText("${tournament.name} – Terminarz", text))
        }
    }
}
