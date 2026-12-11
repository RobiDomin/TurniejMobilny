package com.example.turniejmobilny.ui.standings

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.turniejmobilny.R
import com.example.turniejmobilny.databinding.ItemStandingsRowBinding
import com.example.turniejmobilny.domain.model.StandingsRow
import java.text.NumberFormat
import kotlin.math.ceil

class StandingsAdapter :
    ListAdapter<StandingsRow, StandingsAdapter.StandingsViewHolder>(DiffCallback) {

    private var columnWidths: List<Int> = emptyList()

    fun submitStandings(rows: List<StandingsRow>, header: ViewGroup) {
        val headerCells = header.children.filterIsInstance<TextView>().toList()
        val rowBinding = ItemStandingsRowBinding.inflate(LayoutInflater.from(header.context), header, false)
        val rowCells = rowBinding.root.children.filterIsInstance<TextView>().toList()
        val widths = rowCells.map { it.layoutParams.width }.toMutableList()
        headerCells.forEachIndexed { index, cell ->
            widths[index] = maxOf(widths[index], cell.requiredWidth(cell.text.toString()))
        }
        rowCells[0].setTypeface(null, Typeface.BOLD)
        val formatter = NumberFormat.getIntegerInstance().apply { isGroupingUsed = false }
        rows.forEach { row ->
            row.columnTexts(formatter).forEachIndexed { index, text ->
                if (index != TEAM_COLUMN) {
                    widths[index] = maxOf(widths[index], rowCells[index].requiredWidth(text))
                }
            }
        }
        if (columnWidths != widths) {
            columnWidths = widths
            headerCells.forEachIndexed { index, cell ->
                cell.updateLayoutParams { width = widths[index] }
            }
            notifyItemRangeChanged(0, itemCount)
        }
        submitList(rows)
    }

    private fun TextView.requiredWidth(value: String): Int =
        ceil(paint.measureText(value)).toInt() + paddingStart + paddingEnd

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StandingsViewHolder {
        val binding = ItemStandingsRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StandingsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StandingsViewHolder, position: Int) {
        holder.bind(getItem(position), position, columnWidths)
    }

    class StandingsViewHolder(
        private val binding: ItemStandingsRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val cells = binding.root.children.filterIsInstance<TextView>().toList()
        private val formatter = NumberFormat.getIntegerInstance().apply { isGroupingUsed = false }

        fun bind(row: StandingsRow, index: Int, widths: List<Int>) {
            val context = binding.root.context
            val isLeader = row.position == 1 && row.played > 0

            val bgColor = when {
                isLeader -> ContextCompat.getColor(context, R.color.leader_card_bg)
                index % 2 == 1 -> ContextCompat.getColor(context, R.color.table_row_alt_bg)
                else -> ContextCompat.getColor(context, R.color.md_theme_surface)
            }
            binding.root.setBackgroundColor(bgColor)

            row.columnTexts(formatter).forEachIndexed { i, text ->
                cells[i].text = text
                if (widths.isNotEmpty()) cells[i].updateLayoutParams { width = widths[i] }
            }
            binding.tvColPos.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (isLeader) R.color.leader_gold else R.color.md_theme_onSurface
                )
            )
            binding.tvColPos.setTypeface(null, if (isLeader) Typeface.BOLD else Typeface.NORMAL)

            binding.tvColTeam.setTypeface(null, if (isLeader) Typeface.BOLD else Typeface.NORMAL)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<StandingsRow>() {
        override fun areItemsTheSame(oldItem: StandingsRow, newItem: StandingsRow): Boolean =
            oldItem.teamId == newItem.teamId

        override fun areContentsTheSame(oldItem: StandingsRow, newItem: StandingsRow): Boolean =
            oldItem == newItem
    }

    private companion object {
        const val TEAM_COLUMN = 1

        fun StandingsRow.columnTexts(formatter: NumberFormat) = listOf(
            formatter.format(position), teamName, formatter.format(played), formatter.format(wins),
            formatter.format(draws), formatter.format(losses), formatter.format(goalsFor),
            formatter.format(goalsAgainst),
            if (goalDifference > 0L) "+${formatter.format(goalDifference)}" else formatter.format(goalDifference),
            formatter.format(points)
        )
    }
}
