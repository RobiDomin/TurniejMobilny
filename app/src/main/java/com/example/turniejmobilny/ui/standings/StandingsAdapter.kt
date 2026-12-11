package com.example.turniejmobilny.ui.standings

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.turniejmobilny.R
import com.example.turniejmobilny.databinding.ItemStandingsRowBinding
import com.example.turniejmobilny.domain.model.StandingsRow

class StandingsAdapter :
    ListAdapter<StandingsRow, StandingsAdapter.StandingsViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StandingsViewHolder {
        val binding = ItemStandingsRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StandingsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StandingsViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    class StandingsViewHolder(
        private val binding: ItemStandingsRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(row: StandingsRow, index: Int) {
            val context = binding.root.context
            val isLeader = row.position == 1 && row.played > 0

            val bgColor = when {
                isLeader -> ContextCompat.getColor(context, R.color.leader_card_bg)
                index % 2 == 1 -> ContextCompat.getColor(context, R.color.table_row_alt_bg)
                else -> ContextCompat.getColor(context, R.color.md_theme_surface)
            }
            binding.root.setBackgroundColor(bgColor)

            binding.tvColPos.text = row.position.toString()
            binding.tvColPos.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (isLeader) R.color.leader_gold else R.color.md_theme_onSurface
                )
            )
            binding.tvColPos.setTypeface(null, if (isLeader) Typeface.BOLD else Typeface.NORMAL)

            binding.tvColTeam.text = row.teamName
            binding.tvColTeam.setTypeface(null, if (isLeader) Typeface.BOLD else Typeface.NORMAL)

            binding.tvColPlayed.text = row.played.toString()
            binding.tvColWins.text = row.wins.toString()
            binding.tvColDraws.text = row.draws.toString()
            binding.tvColLosses.text = row.losses.toString()
            binding.tvColGf.text = row.goalsFor.toString()
            binding.tvColGa.text = row.goalsAgainst.toString()
            binding.tvColGd.text = if (row.goalDifference > 0) "+${row.goalDifference}" else row.goalDifference.toString()
            binding.tvColPoints.text = row.points.toString()
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<StandingsRow>() {
        override fun areItemsTheSame(oldItem: StandingsRow, newItem: StandingsRow): Boolean =
            oldItem.teamId == newItem.teamId

        override fun areContentsTheSame(oldItem: StandingsRow, newItem: StandingsRow): Boolean =
            oldItem == newItem
    }
}
