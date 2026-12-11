package com.example.turniejmobilny.ui.standings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.StandingsRow
import com.example.turniejmobilny.util.ShareFormatter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StandingsUiState(
    val isLoading: Boolean = true,
    val hasTournament: Boolean = false,
    val tournamentName: String = "",
    val standings: List<StandingsRow> = emptyList(),
    val leader: StandingsRow? = null
)

sealed class StandingsEvent {
    data class ShowMessage(val message: String) : StandingsEvent()
    data class ShareText(val subject: String, val text: String) : StandingsEvent()
}

class StandingsViewModel(
    private val repository: TournamentRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<StandingsEvent>()
    val events: SharedFlow<StandingsEvent> = _events.asSharedFlow()

    val uiState: StateFlow<StandingsUiState> = combine(
        repository.observeTournament(),
        repository.observeStandings()
    ) { tournament, standings ->
        val leader = standings.firstOrNull()?.takeIf { it.played > 0 }
        StandingsUiState(
            isLoading = false,
            hasTournament = tournament != null,
            tournamentName = tournament?.name.orEmpty(),
            standings = standings,
            leader = leader
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StandingsUiState()
    )

    fun shareStandings() {
        viewModelScope.launch {
            val tournament = repository.observeTournament().first()
            if (tournament == null) {
                _events.emit(StandingsEvent.ShowMessage("Brak aktywnego turnieju do udostępnienia."))
                return@launch
            }
            val standings = repository.observeStandings().first()
            val text = ShareFormatter.formatStandingsText(tournament, standings)
            _events.emit(StandingsEvent.ShareText("${tournament.name} – Tabela ligowa", text))
        }
    }
}
