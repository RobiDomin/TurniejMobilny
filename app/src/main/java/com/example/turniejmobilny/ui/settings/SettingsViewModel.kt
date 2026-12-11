package com.example.turniejmobilny.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.backup.TournamentBackup
import com.example.turniejmobilny.data.preferences.ThemeMode
import com.example.turniejmobilny.data.preferences.ThemePreferences
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.Tournament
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

data class SettingsUiState(
    val tournament: Tournament? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

sealed class SettingsEvent {
    data class ShowMessage(val message: String) : SettingsEvent()
    data class ShowErrorDialog(val title: String, val message: String) : SettingsEvent()
    data object ConfirmOverwriteWithDemo : SettingsEvent()
    data class ConfirmOverwriteWithBackup(val backup: TournamentBackup) : SettingsEvent()
    data class ShareText(val subject: String, val text: String) : SettingsEvent()
}

class SettingsViewModel(
    private val repository: TournamentRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.observeTournament(),
        themePreferences.themeMode
    ) { tournament, mode ->
        SettingsUiState(tournament = tournament, themeMode = mode)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState(themeMode = themePreferences.getThemeMode())
    )

    fun saveTournament(
        name: String,
        discipline: String,
        dateIso: String,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            when (val result = repository.updateTournament(name, discipline, dateIso, durationMinutes)) {
                is OperationResult.Success ->
                    _events.emit(SettingsEvent.ShowMessage("Zapisano ustawienia turnieju."))
                is OperationResult.Error ->
                    _events.emit(SettingsEvent.ShowErrorDialog("Błąd zapisu turnieju", result.message))
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        themePreferences.setThemeMode(mode)
    }

    fun requestLoadDemoData() {
        viewModelScope.launch {
            if (uiState.value.tournament != null) {
                _events.emit(SettingsEvent.ConfirmOverwriteWithDemo)
            } else {
                confirmLoadDemoData()
            }
        }
    }

    fun confirmLoadDemoData() {
        viewModelScope.launch {
            when (val result = repository.loadDemoData()) {
                is OperationResult.Success ->
                    _events.emit(SettingsEvent.ShowMessage("Wczytano dane demonstracyjne „Puchar Miasta”."))
                is OperationResult.Error ->
                    _events.emit(SettingsEvent.ShowErrorDialog("Błąd ładowania danych", result.message))
            }
        }
    }

    suspend fun generateBackupJson(): OperationResult<String> = repository.exportBackupJson()

    fun processImportedJson(rawJson: String) {
        viewModelScope.launch {
            when (val validation = repository.validateBackupJson(rawJson)) {
                is OperationResult.Error -> {
                    _events.emit(
                        SettingsEvent.ShowErrorDialog(
                            "Nieudany import kopii zapasowej",
                            validation.message
                        )
                    )
                }
                is OperationResult.Success -> {
                    if (uiState.value.tournament != null) {
                        _events.emit(SettingsEvent.ConfirmOverwriteWithBackup(validation.data))
                    } else {
                        confirmImportBackup(validation.data)
                    }
                }
            }
        }
    }

    fun confirmImportBackup(backup: TournamentBackup) {
        viewModelScope.launch {
            when (val result = repository.importBackup(backup)) {
                is OperationResult.Success ->
                    _events.emit(SettingsEvent.ShowMessage("Zaimportowano dane turnieju z pliku JSON."))
                is OperationResult.Error ->
                    _events.emit(
                        SettingsEvent.ShowErrorDialog(
                            "Nieudany import kopii zapasowej",
                            result.message
                        )
                    )
            }
        }
    }

    fun shareStandings() {
        viewModelScope.launch {
            val tournament = repository.observeTournament().first()
            if (tournament == null) {
                _events.emit(SettingsEvent.ShowMessage("Brak aktywnego turnieju do udostępnienia."))
                return@launch
            }
            val standings = repository.observeStandings().first()
            val text = ShareFormatter.formatStandingsText(tournament, standings)
            _events.emit(SettingsEvent.ShareText("${tournament.name} – Tabela ligowa", text))
        }
    }

    fun shareSchedule() {
        viewModelScope.launch {
            val tournament = repository.observeTournament().first()
            if (tournament == null) {
                _events.emit(SettingsEvent.ShowMessage("Brak aktywnego turnieju do udostępnienia."))
                return@launch
            }
            val matches = repository.observeMatchesWithTeams().first()
            val text = ShareFormatter.formatScheduleText(tournament, matches)
            _events.emit(SettingsEvent.ShareText("${tournament.name} – Terminarz", text))
        }
    }
}
