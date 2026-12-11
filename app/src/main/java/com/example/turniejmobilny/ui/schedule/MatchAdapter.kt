package com.example.turniejmobilny.ui.schedule

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.turniejmobilny.R
import com.example.turniejmobilny.databinding.ItemMatchBinding
import com.example.turniejmobilny.domain.model.MatchStatus
import com.example.turniejmobilny.domain.model.MatchWithTeams
import com.example.turniejmobilny.util.DateTimeFormatterUtil

class MatchAdapter(
    private val onMatchClick: (MatchWithTeams) -> Unit
) : ListAdapter<MatchWithTeams, MatchAdapter.MatchViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MatchViewHolder(
        private val binding: ItemMatchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MatchWithTeams) {
            val context = binding.root.context
            val match = item.match

            binding.tvMatchDateTime.text = DateTimeFormatterUtil.formatEpochDateTime(match.startTimeEpochMillis)
            binding.tvMatchPitch.text = match.pitch
            binding.tvHomeTeam.text = item.homeTeamName
            binding.tvAwayTeam.text = item.awayTeamName

            if (match.status == MatchStatus.PLAYED && match.homeScore != null && match.awayScore != null) {
                binding.tvMatchScore.text = context.getString(
                    R.string.match_score_format,
                    match.homeScore,
                    match.awayScore
                )
                binding.tvMatchStatus.setText(R.string.match_status_played)
                binding.tvMatchStatus.background.setTint(
                    ContextCompat.getColor(context, R.color.status_played_bg)
                )
                binding.tvMatchStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.status_played_text)
                )
            } else {
                binding.tvMatchScore.setText(R.string.match_vs_placeholder)
                binding.tvMatchStatus.setText(R.string.match_status_scheduled)
                binding.tvMatchStatus.background.setTint(
                    ContextCompat.getColor(context, R.color.status_scheduled_bg)
                )
                binding.tvMatchStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.status_scheduled_text)
                )
            }

            binding.root.setOnClickListener { onMatchClick(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<MatchWithTeams>() {
        override fun areItemsTheSame(oldItem: MatchWithTeams, newItem: MatchWithTeams): Boolean =
            oldItem.match.id == newItem.match.id

        override fun areContentsTheSame(oldItem: MatchWithTeams, newItem: MatchWithTeams): Boolean =
            oldItem == newItem
    }
}
