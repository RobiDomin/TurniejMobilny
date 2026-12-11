package com.example.turniejmobilny.ui.teams

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.DialogTeamFormBinding
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.Team
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class TeamFormDialogFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        val id = args.getLong(KEY_ID)
        val editing = id > 0L
        val binding = DialogTeamFormBinding.inflate(layoutInflater)
        if (savedInstanceState == null && editing) {
            val name = args.getString(KEY_NAME).orEmpty()
            binding.etTeamName.setText(name)
            binding.etTeamName.setSelection(name.length)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (editing) R.string.teams_edit_title else R.string.teams_add_title)
            .setView(binding.root)
            .setPositiveButton(if (editing) R.string.action_save else R.string.action_create, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnShowListener {
            val save = dialog.getButton(DialogInterface.BUTTON_POSITIVE)
            save.setOnClickListener {
                val name = binding.etTeamName.text.toString()
                save.isEnabled = false
                binding.tilTeamName.error = null
                val repository = (requireActivity().application as TurniejMobilnyApp).container.tournamentRepository
                lifecycleScope.launch {
                    val result = if (editing) repository.updateTeam(id, name) else repository.addTeam(name)
                    when (result) {
                        is OperationResult.Success -> dismissAllowingStateLoss()
                        is OperationResult.Error -> {
                            save.isEnabled = true
                            binding.tilTeamName.error = result.message
                        }
                    }
                }
            }
        }
        return dialog
    }

    companion object {
        const val TAG = "team_form"
        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"

        fun newInstance(team: Team?) = TeamFormDialogFragment().apply {
            arguments = bundleOf(KEY_ID to (team?.id ?: 0L), KEY_NAME to team?.name)
        }
    }
}
