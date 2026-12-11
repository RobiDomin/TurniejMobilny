package com.example.turniejmobilny.ui.standings

import android.content.Intent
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
import com.example.turniejmobilny.databinding.FragmentStandingsBinding
import com.example.turniejmobilny.ui.settings.SettingsActivity
import com.example.turniejmobilny.util.simpleFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class StandingsFragment : Fragment() {

    private var _binding: FragmentStandingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StandingsViewModel by viewModels {
        val container = (requireActivity().application as TurniejMobilnyApp).container
        container.simpleFactory { StandingsViewModel(container.tournamentRepository) }
    }

    private lateinit var adapter: StandingsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStandingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = StandingsAdapter()
        binding.rvStandings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStandings.adapter = adapter
        binding.btnShareStandings.setOnClickListener { viewModel.shareStandings() }
        binding.btnExportBackup.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java).apply {
                putExtra(SettingsActivity.EXTRA_EXPORT_BACKUP, true)
            })
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { renderState(it) }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is StandingsEvent.ShowMessage ->
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
                            is StandingsEvent.ShareText -> {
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

    private fun renderState(state: StandingsUiState) {
        if (state.isLoading) {
            binding.layoutEmptyStandings.isVisible = false
            binding.layoutStandingsContent.isVisible = false
            return
        }

        val isEmpty = !state.hasTournament || state.standings.isEmpty()
        binding.layoutEmptyStandings.isVisible = isEmpty
        binding.layoutStandingsContent.isVisible = !isEmpty
        if (isEmpty) return

        val leader = state.leader
        if (leader != null) {
            binding.cardLeader.isVisible = true
            binding.tvLeaderName.text = leader.teamName
            val gdFormatted = if (leader.goalDifference > 0) "+${leader.goalDifference}" else leader.goalDifference.toString()
            binding.tvLeaderStats.text = getString(
                R.string.standings_leader_stats,
                leader.points,
                gdFormatted,
                leader.played
            )
        } else {
            binding.cardLeader.isVisible = false
        }

        adapter.submitStandings(state.standings, binding.tableHeader)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvStandings.adapter = null
        _binding = null
    }
}
