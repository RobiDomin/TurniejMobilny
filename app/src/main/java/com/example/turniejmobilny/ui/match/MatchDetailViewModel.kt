package com.example.turniejmobilny.ui.match

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turniejmobilny.data.repository.TournamentRepository
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.validation.ScoreParseResult
import com.example.turniejmobilny.domain.validation.ScoreParser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MatchDetailUiState(
    val isLoading: Boolean = true,
    val matchWithTeams: MatchWithTeams? = null
)

sealed class MatchDetailEvent {
    data class ShowMessage(val message: String) : MatchDetailEvent()
    data class ShowScoreErrors(val homeError: String?, val awayError: String?) : MatchDetailEvent()
    data object ConfirmRevertToScheduled : MatchDetailEvent()
    data object MatchDeleted : MatchDetailEvent()
}

class MatchDetailViewModel(
    private val matchId: Long,
    private val repository: TournamentRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _events = MutableSharedFlow<MatchDetailEvent>()
    val events: SharedFlow<MatchDetailEvent> = _events.asSharedFlow()

    val uiState: StateFlow<MatchDetailUiState> = repository.observeMatchWithTeams(matchId)
        .map { matchWithTeams ->
            if (matchWithTeams != null && !hasInitializedDraft) {
                hasInitializedDraft = true
                draftStatus = matchWithTeams.match.status
                draftHomeScore = matchWithTeams.match.homeScore?.toString().orEmpty()
                draftAwayScore = matchWithTeams.match.awayScore?.toString().orEmpty()
            }
            MatchDetailUiState(
                isLoading = false,
                matchWithTeams = matchWithTeams
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MatchDetailUiState()
        )

    var hasInitializedDraft: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_INITIALIZED) ?: false
        private set(value) {
            savedStateHandle[KEY_INITIALIZED] = value
        }

    var draftStatus: MatchStatus
        get() = MatchStatus.entries.firstOrNull {
            it.name == savedStateHandle.get<String>(KEY_DRAFT_STATUS)
        } ?: MatchStatus.SCHEDULED
        set(value) {
            savedStateHandle[KEY_DRAFT_STATUS] = value.name
        }

    var draftHomeScore: String
        get() = savedStateHandle.get<String>(KEY_DRAFT_HOME_SCORE) ?: ""
        set(value) {
            savedStateHandle[KEY_DRAFT_HOME_SCORE] = value
        }

    var draftAwayScore: String
        get() = savedStateHandle.get<String>(KEY_DRAFT_AWAY_SCORE) ?: ""
        set(value) {
            savedStateHandle[KEY_DRAFT_AWAY_SCORE] = value
        }

    fun saveResult() {
        val current = uiState.value.matchWithTeams?.match ?: return

        viewModelScope.launch {
            if (draftStatus == MatchStatus.SCHEDULED) {
                if (current.status == MatchStatus.PLAYED &&
                    (current.homeScore != null || current.awayScore != null)
                ) {
                    _events.emit(MatchDetailEvent.ConfirmRevertToScheduled)
                } else {
                    persistResult(MatchStatus.SCHEDULED, null, null)
                }
                return@launch
            }

            val homeParse = ScoreParser.parseNonNegativeScore(draftHomeScore, "Wynik gospodarzy")
            val awayParse = ScoreParser.parseNonNegativeScore(draftAwayScore, "Wynik gości")

            val homeError = (homeParse as? ScoreParseResult.Invalid)?.message
            val awayError = (awayParse as? ScoreParseResult.Invalid)?.message
            if (homeError != null || awayError != null) {
                _events.emit(MatchDetailEvent.ShowScoreErrors(homeError, awayError))
                return@launch
            }

            persistResult(
                status = MatchStatus.PLAYED,
                homeScore = (homeParse as ScoreParseResult.Valid).score,
                awayScore = (awayParse as ScoreParseResult.Valid).score
            )
        }
    }

    fun confirmRevertToScheduled() {
        viewModelScope.launch {
            draftHomeScore = ""
            draftAwayScore = ""
            persistResult(MatchStatus.SCHEDULED, null, null)
        }
    }

    fun deleteMatch() {
        viewModelScope.launch {
            when (val result = repository.deleteMatch(matchId)) {
                is OperationResult.Success -> _events.emit(MatchDetailEvent.MatchDeleted)
                is OperationResult.Error -> _events.emit(MatchDetailEvent.ShowMessage(result.message))
            }
        }
    }

    private suspend fun persistResult(
        status: MatchStatus,
        homeScore: Int?,
        awayScore: Int?
    ) {
        when (val result = repository.updateMatchResult(matchId, status, homeScore, awayScore)) {
            is OperationResult.Success ->
                _events.emit(MatchDetailEvent.ShowMessage("Zapisano dane spotkania."))
            is OperationResult.Error ->
                _events.emit(MatchDetailEvent.ShowMessage(result.message))
        }
    }

    private companion object {
        const val KEY_INITIALIZED = "key_initialized"
        const val KEY_DRAFT_STATUS = "key_draft_status"
        const val KEY_DRAFT_HOME_SCORE = "key_draft_home_score"
        const val KEY_DRAFT_AWAY_SCORE = "key_draft_away_score"
    }
}
