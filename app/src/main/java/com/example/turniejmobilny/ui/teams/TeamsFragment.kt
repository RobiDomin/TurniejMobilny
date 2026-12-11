package com.example.turniejmobilny.ui.teams

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.FragmentTeamsBinding
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.util.simpleFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class TeamsFragment : Fragment() {

    private var _binding: FragmentTeamsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TeamsViewModel by viewModels {
        val container = (requireActivity().application as TurniejMobilnyApp).container
        container.simpleFactory { TeamsViewModel(container.tournamentRepository) }
    }

    private lateinit var adapter: TeamAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeamsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TeamAdapter(
            onEditClick = { team -> showTeamDialog(existingTeam = team) },
            onDeleteClick = { team -> viewModel.requestDeleteTeam(team) }
        )

        binding.rvTeams.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTeams.adapter = adapter
        binding.fabAddTeam.setOnClickListener { showTeamDialog(existingTeam = null) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { renderState(it) }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is TeamsEvent.ShowMessage ->
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
                            is TeamsEvent.ConfirmDelete ->
                                showDeleteConfirmation(event.team, event.matchCount)
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: TeamsUiState) {
        if (state.isLoading) {
            binding.rvTeams.isVisible = false
            binding.layoutEmptyTeams.isVisible = false
            binding.fabAddTeam.isVisible = false
            return
        }

        binding.fabAddTeam.isVisible = state.hasTournament

        if (!state.hasTournament) {
            binding.rvTeams.isVisible = false
            binding.layoutEmptyTeams.isVisible = true
            binding.tvEmptyTeamsTitle.setText(R.string.teams_empty_title)
            binding.tvEmptyTeamsSubtitle.setText(R.string.teams_no_tournament_subtitle)
            return
        }

        adapter.submitList(state.teams)
        val isEmpty = state.teams.isEmpty()
        binding.rvTeams.isVisible = !isEmpty
        binding.layoutEmptyTeams.isVisible = isEmpty
        if (isEmpty) {
            binding.tvEmptyTeamsTitle.setText(R.string.teams_empty_title)
            binding.tvEmptyTeamsSubtitle.setText(R.string.teams_empty_subtitle)
        }
    }

    private fun showTeamDialog(existingTeam: Team?) {
        if (childFragmentManager.findFragmentByTag(TeamFormDialogFragment.TAG) == null) {
            TeamFormDialogFragment.newInstance(existingTeam)
                .showNow(childFragmentManager, TeamFormDialogFragment.TAG)
        }
    }

    private fun showDeleteConfirmation(team: Team, matchCount: Int) {
        val message = if (matchCount > 0) {
            getString(R.string.teams_delete_with_matches, team.name, matchCount)
        } else {
            getString(R.string.teams_delete_no_matches, team.name)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.teams_delete_title)
            .setMessage(message)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                viewModel.confirmDeleteTeam(team, matchCount)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvTeams.adapter = null
        _binding = null
    }
}
