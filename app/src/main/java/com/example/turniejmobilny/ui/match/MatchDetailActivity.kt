package com.example.turniejmobilny.ui.match

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.ActivityMatchDetailBinding
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.ui.schedule.MatchFormDialogFragment
import com.example.turniejmobilny.util.AppViewModelFactory
import com.example.turniejmobilny.util.DateTimeFormatterUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MatchDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchDetailBinding
    private var isProgrammaticUpdate = false

    private val matchId: Long by lazy {
        intent.getLongExtra(EXTRA_MATCH_ID, -1L)
    }

    private val viewModel: MatchDetailViewModel by viewModels {
        val repository = (application as TurniejMobilnyApp).container.tournamentRepository
        AppViewModelFactory.withSavedState { savedStateHandle ->
            MatchDetailViewModel(matchId, repository, savedStateHandle)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMatchDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupToolbar()
        setupInputs()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { renderState(it) }
                }
                launch {
                    viewModel.events.collect { handleEvent(it) }
                }
            }
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
            val bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.matchDetailRoot.updatePadding(left = bars.left, right = bars.right)
            binding.appBarLayout.updatePadding(top = bars.top)
            val bottom = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()).bottom
            binding.matchDetailScroll.updatePadding(bottom = bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back_24)
        binding.toolbar.setNavigationContentDescription(R.string.action_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupInputs() {
        binding.toggleMatchStatus.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked || isProgrammaticUpdate) return@addOnButtonCheckedListener
            val status = if (checkedId == R.id.btnStatusPlayed) {
                MatchStatus.PLAYED
            } else {
                MatchStatus.SCHEDULED
            }
            viewModel.draftStatus = status
            updateScoreInputsEnabled(status)
        }

        binding.etHomeScore.doAfterTextChanged { text ->
            if (!isProgrammaticUpdate) {
                viewModel.draftHomeScore = text?.toString().orEmpty()
                binding.tilHomeScore.error = null
            }
        }

        binding.etAwayScore.doAfterTextChanged { text ->
            if (!isProgrammaticUpdate) {
                viewModel.draftAwayScore = text?.toString().orEmpty()
                binding.tilAwayScore.error = null
            }
        }

        binding.btnSaveResult.setOnClickListener {
            binding.tilHomeScore.error = null
            binding.tilAwayScore.error = null
            viewModel.saveResult()
        }

        binding.btnEditMetadata.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag(MatchFormDialogFragment.TAG) != null) return@setOnClickListener
            val match = viewModel.uiState.value.matchWithTeams?.match ?: return@setOnClickListener
            MatchFormDialogFragment.newEditInstance(match)
                .showNow(supportFragmentManager, MatchFormDialogFragment.TAG)
        }

        binding.btnDeleteMatch.setOnClickListener {
            val current = viewModel.uiState.value.matchWithTeams ?: return@setOnClickListener
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.match_detail_delete_title)
                .setMessage(
                    getString(
                        R.string.match_detail_delete_message,
                        current.homeTeamName,
                        current.awayTeamName
                    )
                )
                .setPositiveButton(R.string.action_delete) { _, _ ->
                    viewModel.deleteMatch()
                }
                .setNegativeButton(R.string.action_cancel, null)
                .show()
        }
    }

    private fun renderState(state: MatchDetailUiState) {
        if (state.isLoading) {
            binding.layoutMatchContent.isVisible = false
            binding.tvMatchNotFound.isVisible = false
            return
        }

        val item = state.matchWithTeams
        if (item == null) {
            binding.layoutMatchContent.isVisible = false
            binding.tvMatchNotFound.isVisible = true
            return
        }

        binding.tvMatchNotFound.isVisible = false
        binding.layoutMatchContent.isVisible = true

        val match = item.match
        binding.tvDetailHomeTeam.text = item.homeTeamName
        binding.tvDetailAwayTeam.text = item.awayTeamName
        binding.tvDetailDateTime.text = DateTimeFormatterUtil.formatEpochDateTime(match.startTimeEpochMillis)
        binding.tvDetailPitch.text = match.pitch
        binding.tilHomeScore.hint = getString(R.string.match_detail_home_score_label, item.homeTeamName)
        binding.tilAwayScore.hint = getString(R.string.match_detail_away_score_label, item.awayTeamName)

        if (match.status == MatchStatus.PLAYED && match.homeScore != null && match.awayScore != null) {
            binding.tvDetailScore.text = getString(
                R.string.match_score_format,
                match.homeScore,
                match.awayScore
            )
            binding.tvDetailStatusBadge.setText(R.string.match_status_played)
            binding.tvDetailStatusBadge.background.setTint(
                ContextCompat.getColor(this, R.color.status_played_bg)
            )
            binding.tvDetailStatusBadge.setTextColor(
                ContextCompat.getColor(this, R.color.status_played_text)
            )
        } else {
            binding.tvDetailScore.setText(R.string.match_vs_placeholder)
            binding.tvDetailStatusBadge.setText(R.string.match_status_scheduled)
            binding.tvDetailStatusBadge.background.setTint(
                ContextCompat.getColor(this, R.color.status_scheduled_bg)
            )
            binding.tvDetailStatusBadge.setTextColor(
                ContextCompat.getColor(this, R.color.status_scheduled_text)
            )
        }

        isProgrammaticUpdate = true
        val draftStatus = viewModel.draftStatus
        val targetStatusButton = if (draftStatus == MatchStatus.PLAYED) {
            R.id.btnStatusPlayed
        } else {
            R.id.btnStatusScheduled
        }
        if (binding.toggleMatchStatus.checkedButtonId != targetStatusButton) {
            binding.toggleMatchStatus.check(targetStatusButton)
        }
        if (binding.etHomeScore.text?.toString().orEmpty() != viewModel.draftHomeScore) {
            binding.etHomeScore.setText(viewModel.draftHomeScore)
        }
        if (binding.etAwayScore.text?.toString().orEmpty() != viewModel.draftAwayScore) {
            binding.etAwayScore.setText(viewModel.draftAwayScore)
        }
        updateScoreInputsEnabled(draftStatus)
        isProgrammaticUpdate = false
    }

    private fun updateScoreInputsEnabled(status: MatchStatus) {
        val isPlayed = status == MatchStatus.PLAYED
        binding.tilHomeScore.isEnabled = isPlayed
        binding.tilAwayScore.isEnabled = isPlayed
        binding.etHomeScore.isEnabled = isPlayed
        binding.etAwayScore.isEnabled = isPlayed
        binding.tvScheduledHint.isVisible = !isPlayed
        if (!isPlayed) {
            binding.tilHomeScore.error = null
            binding.tilAwayScore.error = null
        }
    }

    private fun handleEvent(event: MatchDetailEvent) {
        when (event) {
            is MatchDetailEvent.ShowMessage ->
                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
            is MatchDetailEvent.ShowScoreErrors -> {
                binding.tilHomeScore.error = event.homeError
                binding.tilAwayScore.error = event.awayError
            }
            MatchDetailEvent.ConfirmRevertToScheduled -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.match_detail_revert_title)
                    .setMessage(R.string.match_detail_revert_message)
                    .setPositiveButton(R.string.action_confirm) { _, _ ->
                        viewModel.confirmRevertToScheduled()
                    }
                    .setNegativeButton(R.string.action_cancel, null)
                    .show()
            }
            MatchDetailEvent.MatchDeleted -> finish()
        }
    }

    companion object {
        const val EXTRA_MATCH_ID = "extra_match_id"
    }
}
