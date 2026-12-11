package com.example.turniejmobilny.ui.home

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.DialogTournamentFormBinding
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.Tournament
import com.example.turniejmobilny.domain.validation.TournamentValidator
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class TournamentFormDialogFragment : DialogFragment() {
    private var form: DialogTournamentFormBinding? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogTournamentFormBinding.inflate(layoutInflater)
        form = binding
        if (savedInstanceState == null) {
            binding.etTournamentDiscipline.setText(R.string.tournament_default_discipline)
            binding.etTournamentDate.setText(LocalDate.now().toString())
            binding.etTournamentDuration.setText(Tournament.DEFAULT_MATCH_DURATION_MINUTES.toString())
        }
        binding.etTournamentDate.setOnClickListener {
            val date = binding.etTournamentDate.text.toString().trim()
                .takeIf(TournamentValidator::isValidIsoDate)?.let(LocalDate::parse) ?: LocalDate.now()
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.match_form_pick_date))
                .setSelection(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build()
            bindPicker(picker)
            picker.showNow(parentFragmentManager, DATE_TAG)
        }
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.tournament_create_title)
            .setView(binding.root)
            .setPositiveButton(R.string.action_create, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()
        dialog.setOnShowListener {
            val save = dialog.getButton(DialogInterface.BUTTON_POSITIVE)
            save.setOnClickListener {
                save.isEnabled = false
                binding.tilTournamentName.error = null
                val repository = (requireActivity().application as TurniejMobilnyApp).container.tournamentRepository
                lifecycleScope.launch {
                    val result = repository.createTournament(
                        name = binding.etTournamentName.text.toString(),
                        discipline = binding.etTournamentDiscipline.text.toString(),
                        dateIso = binding.etTournamentDate.text.toString(),
                        matchDurationMinutes = binding.etTournamentDuration.text.toString().trim().toIntOrNull() ?: -1
                    )
                    when (result) {
                        is OperationResult.Success -> dismissAllowingStateLoss()
                        is OperationResult.Error -> {
                            save.isEnabled = true
                            form?.tilTournamentName?.error = result.message
                        }
                    }
                }
            }
        }
        return dialog
    }

    override fun onStart() {
        super.onStart()
        @Suppress("UNCHECKED_CAST")
        (parentFragmentManager.findFragmentByTag(DATE_TAG) as? MaterialDatePicker<Long>)?.let(::bindPicker)
    }

    private fun bindPicker(picker: MaterialDatePicker<Long>) {
        picker.clearOnPositiveButtonClickListeners()
        picker.addOnPositiveButtonClickListener { millis ->
            form?.etTournamentDate?.setText(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString())
        }
    }

    override fun onDestroyView() {
        form = null
        super.onDestroyView()
    }

    companion object {
        const val TAG = "tournament_form"
        private const val DATE_TAG = "tournament_date_picker"
    }
}
