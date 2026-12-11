package com.example.turniejmobilny.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.FragmentHomeBinding
import com.example.turniejmobilny.domain.model.Tournament
import com.example.turniejmobilny.ui.MainActivity
import com.example.turniejmobilny.ui.match.MatchDetailActivity
import com.example.turniejmobilny.ui.settings.SettingsActivity
import com.example.turniejmobilny.util.DateTimeFormatterUtil
import com.example.turniejmobilny.util.simpleFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        val container = (requireActivity().application as TurniejMobilnyApp).container
        container.simpleFactory { HomeViewModel(container.tournamentRepository) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCreateTournament.setOnClickListener { showCreateTournamentDialog() }
        binding.btnLoadDemo.setOnClickListener { viewModel.loadDemoData() }
        binding.btnQuickSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
        binding.btnSeeFullStandings.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.nav_standings)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { renderState(it) }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is HomeEvent.ShowMessage ->
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: HomeUiState) {
        if (state.isLoading) {
            binding.cardEmptyWelcome.isVisible = false
            binding.layoutDashboard.isVisible = false
            return
        }

        val tournament = state.tournament
        if (tournament == null) {
            binding.cardEmptyWelcome.isVisible = true
            binding.layoutDashboard.isVisible = false
            return
        }

        binding.cardEmptyWelcome.isVisible = false
        binding.layoutDashboard.isVisible = true

        binding.tvTournamentDiscipline.text = tournament.discipline.uppercase()
        binding.tvTournamentName.text = tournament.name
        binding.tvTournamentDate.text = getString(
            R.string.tournament_date_display_format,
            DateTimeFormatterUtil.formatIsoDateToPolish(tournament.dateIso)
        )
        binding.tvTournamentDuration.text = getString(
            R.string.home_duration_chip,
            tournament.matchDurationMinutes
        )

        binding.tvStatTeams.text = String.format(java.util.Locale.getDefault(), "%d", state.teamCount)
        binding.tvStatMatches.text = String.format(java.util.Locale.getDefault(), "%d", state.matchCount)
        binding.tvStatPlayed.text = String.format(java.util.Locale.getDefault(), "%d", state.playedMatchCount)

        val percent = if (state.matchCount > 0) {
            (state.playedMatchCount * 100) / state.matchCount
        } else {
            0
        }
        binding.progressTournament.setProgressCompat(percent, true)
        binding.tvProgressSummary.text = getString(
            R.string.home_progress_format,
            state.playedMatchCount,
            state.matchCount,
            percent
        )

        val nextMatch = state.nextMatch
        if (nextMatch != null) {
            binding.layoutNextMatchContent.isVisible = true
            binding.tvNoNextMatch.isVisible = false
            binding.tvNextMatchTeams.text = getString(
                R.string.home_match_versus,
                nextMatch.homeTeamName,
                nextMatch.awayTeamName
            )
            val dateTime = DateTimeFormatterUtil.formatEpochDateTime(nextMatch.match.startTimeEpochMillis)
            binding.tvNextMatchMeta.text = getString(
                R.string.home_next_match_meta,
                dateTime,
                nextMatch.match.pitch
            )
            binding.cardNextMatch.setOnClickListener {
                val intent = Intent(requireContext(), MatchDetailActivity::class.java).apply {
                    putExtra(MatchDetailActivity.EXTRA_MATCH_ID, nextMatch.match.id)
                }
                startActivity(intent)
            }
        } else {
            binding.layoutNextMatchContent.isVisible = false
            binding.tvNoNextMatch.isVisible = true
            binding.cardNextMatch.setOnClickListener(null)
        }

        binding.containerStandingsPreview.removeAllViews()
        if (state.standingsPreview.isEmpty()) {
            binding.tvNoStandingsYet.isVisible = true
        } else {
            binding.tvNoStandingsYet.isVisible = false
            state.standingsPreview.forEach { row ->
                val textView = TextView(requireContext()).apply {
                    setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
                    text = getString(
                        R.string.home_standings_mini_row,
                        row.position,
                        row.teamName,
                        row.points,
                        row.played,
                        row.goalsFor,
                        row.goalsAgainst
                    )
                    setPadding(0, 8, 0, 8)
                }
                binding.containerStandingsPreview.addView(textView)
            }
        }
    }

    private fun showCreateTournamentDialog() {
        if (childFragmentManager.findFragmentByTag(TournamentFormDialogFragment.TAG) == null) {
            TournamentFormDialogFragment().showNow(childFragmentManager, TournamentFormDialogFragment.TAG)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
