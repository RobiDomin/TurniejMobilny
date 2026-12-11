package com.example.turniejmobilny.ui.teams

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.turniejmobilny.R
import com.example.turniejmobilny.databinding.ItemTeamBinding
import com.example.turniejmobilny.domain.model.Team

class TeamAdapter(
    private val onEditClick: (Team) -> Unit,
    private val onDeleteClick: (Team) -> Unit
) : ListAdapter<TeamUiItem, TeamAdapter.TeamViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamViewHolder {
        val binding = ItemTeamBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TeamViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TeamViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TeamViewHolder(
        private val binding: ItemTeamBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TeamUiItem) {
            val team = item.team
            binding.tvTeamMonogram.text = buildMonogram(team.name)
            binding.tvTeamName.text = team.name
            binding.tvTeamMatchesSummary.text = binding.root.context.getString(
                R.string.teams_matches_summary,
                item.totalMatches,
                item.playedMatches
            )
            binding.btnEditTeam.setOnClickListener { onEditClick(team) }
            binding.btnDeleteTeam.setOnClickListener { onDeleteClick(team) }
        }

        private fun buildMonogram(name: String): String {
            val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
                words.size == 1 -> words[0].take(2).uppercase()
                else -> "?"
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<TeamUiItem>() {
        override fun areItemsTheSame(oldItem: TeamUiItem, newItem: TeamUiItem): Boolean =
            oldItem.team.id == newItem.team.id

        override fun areContentsTheSame(oldItem: TeamUiItem, newItem: TeamUiItem): Boolean =
            oldItem == newItem
    }
}
