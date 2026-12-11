package com.example.turniejmobilny.ui.schedule

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.FragmentScheduleBinding
import com.example.turniejmobilny.domain.model.MatchFilter
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.ui.match.MatchDetailActivity
import com.example.turniejmobilny.util.simpleFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleViewModel by viewModels {
        val container = (requireActivity().application as TurniejMobilnyApp).container
        container.simpleFactory { ScheduleViewModel(container.tournamentRepository) }
    }

    private lateinit var adapter: MatchAdapter
    private var currentTeams: List<Team> = emptyList()
    private var isUpdatingFilters = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MatchAdapter { item ->
            val intent = Intent(requireContext(), MatchDetailActivity::class.java).apply {
                putExtra(MatchDetailActivity.EXTRA_MATCH_ID, item.match.id)
            }
            startActivity(intent)
        }

        binding.rvSchedule.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSchedule.adapter = adapter

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            if (isUpdatingFilters) return@setOnCheckedStateChangeListener
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chipScheduled -> MatchFilter.SCHEDULED
                R.id.chipPlayed -> MatchFilter.PLAYED
                else -> MatchFilter.ALL
            }
            viewModel.setStatusFilter(filter)
        }

        binding.actTeamFilter.setOnItemClickListener { _, _, position, _ ->
            if (position == 0) {
                viewModel.setTeamFilter(null)
            } else {
                val team = currentTeams.getOrNull(position - 1)
                viewModel.setTeamFilter(team?.id)
            }
        }

        binding.btnShareSchedule.setOnClickListener { viewModel.shareSchedule() }
        binding.fabAddMatch.setOnClickListener {
            if (parentFragmentManager.findFragmentByTag(MatchFormDialogFragment.TAG) != null) return@setOnClickListener
            MatchFormDialogFragment.newCreateInstance()
                .showNow(parentFragmentManager, MatchFormDialogFragment.TAG)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { renderState(it) }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is ScheduleEvent.ShowMessage ->
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
                            is ScheduleEvent.ShareText -> {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, event.subject)
                                    putExtra(Intent.EXTRA_TEXT, event.text)
                                }
                                startActivity(
                                    Intent.createChooser(intent, getString(R.string.share_chooser_title))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: ScheduleUiState) {
        if (state.isLoading) {
            binding.cardScheduleFilters.isVisible = false
            binding.rvSchedule.isVisible = false
            binding.layoutEmptySchedule.isVisible = false
            binding.fabAddMatch.isVisible = false
            return
        }

        val canAddMatch = state.hasTournament && state.teams.size >= 2
        binding.fabAddMatch.isVisible = canAddMatch
        binding.cardScheduleFilters.isVisible = state.hasTournament
        binding.btnShareSchedule.isEnabled = state.totalMatchesCount > 0

        if (!state.hasTournament) {
            binding.rvSchedule.isVisible = false
            binding.layoutEmptySchedule.isVisible = true
            binding.tvEmptyScheduleTitle.setText(R.string.schedule_empty_title)
            binding.tvEmptyScheduleSubtitle.setText(R.string.teams_no_tournament_subtitle)
            return
        }

        currentTeams = state.teams
        val options = listOf(getString(R.string.schedule_filter_all_teams)) + state.teams.map { it.name }
        val teamAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, options)
        binding.actTeamFilter.setAdapter(teamAdapter)

        val selectedTeamName = state.selectedTeamId?.let { id ->
            state.teams.firstOrNull { it.id == id }?.name
        } ?: getString(R.string.schedule_filter_all_teams)
        binding.actTeamFilter.setText(selectedTeamName, false)

        val targetChipId = when (state.statusFilter) {
            MatchFilter.ALL -> R.id.chipAll
            MatchFilter.SCHEDULED -> R.id.chipScheduled
            MatchFilter.PLAYED -> R.id.chipPlayed
        }
        if (binding.chipGroupStatus.checkedChipId != targetChipId) {
            isUpdatingFilters = true
            binding.chipGroupStatus.check(targetChipId)
            isUpdatingFilters = false
        }

        adapter.submitList(state.filteredMatches)
        val isEmpty = state.filteredMatches.isEmpty()
        binding.rvSchedule.isVisible = !isEmpty
        binding.layoutEmptySchedule.isVisible = isEmpty
        if (isEmpty) {
            binding.tvEmptyScheduleTitle.setText(R.string.schedule_empty_title)
            binding.tvEmptyScheduleSubtitle.setText(
                if (state.teams.size < 2) R.string.schedule_need_two_teams else R.string.schedule_empty_subtitle
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
