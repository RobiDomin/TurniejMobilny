package com.example.turniejmobilny.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.backup.BackupFile
import com.example.turniejmobilny.backup.TournamentBackup
import com.example.turniejmobilny.data.preferences.ThemeMode
import com.example.turniejmobilny.data.preferences.ThemePreferences
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.Tournament
import com.example.turniejmobilny.util.ShareFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

data class SettingsUiState(
    val tournament: Tournament? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

sealed class SettingsEvent {
    data class ShowMessage(val message: String) : SettingsEvent()
    data class ShowErrorDialog(val title: String, val message: String) : SettingsEvent()
    data class ShareText(val subject: String, val text: String) : SettingsEvent()
}

sealed interface PendingOverwrite {
    data object Demo : PendingOverwrite
    data class Backup(val data: TournamentBackup) : PendingOverwrite
}

class SettingsViewModel(
    private val repository: TournamentRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _pendingOverwrite = MutableStateFlow<PendingOverwrite?>(null)
    val pendingOverwrite = _pendingOverwrite.asStateFlow()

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
        if (!_busy.value && _pendingOverwrite.value == null) {
            _pendingOverwrite.value = PendingOverwrite.Demo
        }
    }

    fun finishOverwrite(confirmed: Boolean) {
        val pending = _pendingOverwrite.value ?: return
        _pendingOverwrite.value = null
        if (!confirmed) return
        runBackupOperation {
            when (pending) {
                PendingOverwrite.Demo -> when (val result = repository.loadDemoData(replaceExisting = true)) {
                    is OperationResult.Success ->
                        _events.emit(SettingsEvent.ShowMessage("Wczytano dane demonstracyjne „Puchar Miasta”."))
                    is OperationResult.Error ->
                        _events.emit(SettingsEvent.ShowErrorDialog("Błąd ładowania danych", result.message))
                }
                is PendingOverwrite.Backup -> when (val result = repository.importBackup(pending.data)) {
                    is OperationResult.Success ->
                        _events.emit(SettingsEvent.ShowMessage("Zaimportowano dane turnieju z pliku JSON."))
                    is OperationResult.Error -> showImportError(result.message)
                }
            }
        }
    }

    fun exportBackup(openStream: () -> OutputStream?) = runBackupOperation {
        when (val result = repository.exportBackupJson()) {
            is OperationResult.Error ->
                _events.emit(SettingsEvent.ShowErrorDialog("Eksport kopii zapasowej", result.message))
            is OperationResult.Success -> {
                val error = withContext(Dispatchers.IO) {
                    try {
                        val bytes = BackupFile.encode(result.data)
                        val stream = openStream() ?: throw IOException("Brak strumienia zapisu.")
                        stream.use { it.write(bytes) }
                        null
                    } catch (_: BackupFile.TooLarge) {
                        BackupFile.SIZE_ERROR
                    } catch (_: IOException) {
                        "Nie udało się zapisać kopii zapasowej."
                    } catch (_: SecurityException) {
                        "Brak dostępu do pliku kopii zapasowej."
                    }
                }
                if (error == null) {
                    _events.emit(SettingsEvent.ShowMessage("Zapisano plik kopii zapasowej."))
                } else {
                    _events.emit(SettingsEvent.ShowErrorDialog("Eksport kopii zapasowej", error))
                }
            }
        }
    }

    fun readBackup(openStream: () -> InputStream?) = runBackupOperation {
        try {
            val json = withContext(Dispatchers.IO) {
                val stream = openStream() ?: throw IOException("Brak strumienia odczytu.")
                stream.use { BackupFile.read(it) }
            }
            when (val result = repository.validateBackupJson(json)) {
                is OperationResult.Error -> showImportError(result.message)
                is OperationResult.Success -> _pendingOverwrite.value = PendingOverwrite.Backup(result.data)
            }
        } catch (_: BackupFile.TooLarge) {
            showImportError(BackupFile.SIZE_ERROR)
        } catch (_: IOException) {
            showImportError("Nie udało się odczytać kopii zapasowej jako pliku UTF-8.")
        } catch (_: SecurityException) {
            showImportError("Brak dostępu do pliku kopii zapasowej.")
        }
    }

    private fun runBackupOperation(operation: suspend () -> Unit) {
        if (_busy.value || _pendingOverwrite.value != null) return
        _busy.value = true
        viewModelScope.launch {
            try {
                operation()
            } finally {
                _busy.value = false
            }
        }
    }

    private suspend fun showImportError(message: String) {
        _events.emit(SettingsEvent.ShowErrorDialog("Nieudany import kopii zapasowej", message))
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
