package com.example.turniejmobilny.ui.schedule

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.databinding.DialogMatchFormBinding
import com.example.turniejmobilny.domain.model.Match
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.domain.model.Team
import com.example.turniejmobilny.util.DateTimeFormatterUtil
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class MatchFormDialogFragment : DialogFragment() {

    private var _binding: DialogMatchFormBinding? = null
    private val binding get() = _binding!!

    private var teams: List<Team> = emptyList()
    private var selectedHomeTeamId: Long = -1L
    private var selectedAwayTeamId: Long = -1L
    private var selectedDate: LocalDate = LocalDate.now()
    private var selectedHour: Int = 10
    private var selectedMinute: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            selectedHomeTeamId = savedInstanceState.getLong(KEY_HOME_TEAM_ID, -1L)
            selectedAwayTeamId = savedInstanceState.getLong(KEY_AWAY_TEAM_ID, -1L)
            selectedDate = LocalDate.parse(
                savedInstanceState.getString(KEY_DATE_ISO, LocalDate.now().toString())
            )
            selectedHour = savedInstanceState.getInt(KEY_HOUR, 10)
            selectedMinute = savedInstanceState.getInt(KEY_MINUTE, 0)
        } else {
            val args = requireArguments()
            selectedHomeTeamId = args.getLong(ARG_HOME_TEAM_ID, -1L)
            selectedAwayTeamId = args.getLong(ARG_AWAY_TEAM_ID, -1L)
            val initialMillis = args.getLong(ARG_START_TIME, -1L)
            if (initialMillis > 0L) {
                selectedDate = DateTimeFormatterUtil.extractLocalDate(initialMillis)
                val time = DateTimeFormatterUtil.extractLocalTime(initialMillis)
                selectedHour = time.hour
                selectedMinute = time.minute
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogMatchFormBinding.inflate(layoutInflater)
        val editMatchId = requireArguments().getLong(ARG_MATCH_ID, -1L).takeIf { it > 0L }

        if (savedInstanceState == null) {
            binding.etMatchPitch.setText(requireArguments().getString(ARG_PITCH, ""))
        }
        updateDateTimeFields()

        binding.etMatchDate.setOnClickListener { showDatePicker() }
        binding.etMatchTime.setOnClickListener { showTimePicker() }

        val titleRes = if (editMatchId == null) R.string.match_form_create_title else R.string.match_form_edit_title
        val positiveRes = if (editMatchId == null) R.string.action_create else R.string.action_save

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(titleRes)
            .setView(binding.root)
            .setPositiveButton(positiveRes, null)
            .setNegativeButton(R.string.action_cancel, null)
            .create()

        dialog.setOnShowListener {
            loadTeamsIntoDropdowns()
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).isEnabled = false
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                submitForm(editMatchId, dialog)
            }
        }
        return dialog
    }

    private fun loadTeamsIntoDropdowns() {
        val repository = (requireActivity().application as TurniejMobilnyApp).container.tournamentRepository
        lifecycleScope.launch {
            teams = repository.observeTeams().first()
            if (_binding == null) return@launch

            val names = teams.map { it.name }
            val homeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)
            val awayAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)
            binding.actHomeTeam.setAdapter(homeAdapter)
            binding.actAwayTeam.setAdapter(awayAdapter)

            if (selectedHomeTeamId <= 0L && teams.isNotEmpty()) {
                selectedHomeTeamId = teams[0].id
            }
            if (selectedAwayTeamId <= 0L && teams.size >= 2) {
                selectedAwayTeamId = teams[1].id
            }

            teams.firstOrNull { it.id == selectedHomeTeamId }?.let {
                binding.actHomeTeam.setText(it.name, false)
            }
            teams.firstOrNull { it.id == selectedAwayTeamId }?.let {
                binding.actAwayTeam.setText(it.name, false)
            }

            binding.actHomeTeam.setOnItemClickListener { _, _, position, _ ->
                selectedHomeTeamId = teams[position].id
                binding.tvMatchFormError.isVisible = false
            }
            (dialog as? AlertDialog)?.getButton(DialogInterface.BUTTON_POSITIVE)?.isEnabled = teams.size >= 2
            binding.actAwayTeam.setOnItemClickListener { _, _, position, _ ->
                selectedAwayTeamId = teams[position].id
                binding.tvMatchFormError.isVisible = false
            }
        }
    }

    private fun showDatePicker() {
        val initialSelection = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.match_form_pick_date))
            .setSelection(initialSelection)
            .build()
        bindDatePicker(picker)
        picker.showNow(parentFragmentManager, DATE_PICKER_TAG)
    }

    private fun showTimePicker() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(selectedHour)
            .setMinute(selectedMinute)
            .setTitleText(getString(R.string.match_form_pick_time))
            .build()
        bindTimePicker(picker)
        picker.showNow(parentFragmentManager, TIME_PICKER_TAG)
    }

    override fun onStart() {
        super.onStart()
        @Suppress("UNCHECKED_CAST")
        (parentFragmentManager.findFragmentByTag(DATE_PICKER_TAG) as? MaterialDatePicker<Long>)
            ?.let(::bindDatePicker)
        (parentFragmentManager.findFragmentByTag(TIME_PICKER_TAG) as? MaterialTimePicker)
            ?.let(::bindTimePicker)
    }

    private fun bindDatePicker(picker: MaterialDatePicker<Long>) {
        picker.clearOnPositiveButtonClickListeners()
        picker.addOnPositiveButtonClickListener { millis ->
            selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            updateDateTimeFields()
        }
    }

    private fun bindTimePicker(picker: MaterialTimePicker) {
        picker.clearOnPositiveButtonClickListeners()
        picker.addOnPositiveButtonClickListener {
            selectedHour = picker.hour
            selectedMinute = picker.minute
            updateDateTimeFields()
        }
    }

    private fun updateDateTimeFields() {
        binding.etMatchDate.setText(DateTimeFormatterUtil.formatIsoDateToPolish(selectedDate.toString()))
        binding.etMatchTime.setText(DateTimeFormatterUtil.formatLocalTime(LocalTime.of(selectedHour, selectedMinute)))
    }

    private fun submitForm(editMatchId: Long?, dialog: AlertDialog) {
        binding.tvMatchFormError.isVisible = false
        val time = LocalTime.of(selectedHour, selectedMinute)
        val originalStart = requireArguments().getLong(ARG_START_TIME, -1L)
        val unchanged = originalStart > 0L &&
            DateTimeFormatterUtil.extractLocalDate(originalStart) == selectedDate &&
            DateTimeFormatterUtil.extractLocalTime(originalStart).withSecond(0).withNano(0) == time
        val startMillis = if (unchanged) originalStart else DateTimeFormatterUtil.combineDateAndTime(selectedDate, time)
        if (startMillis == null) {
            binding.tvMatchFormError.setText(R.string.match_form_invalid_local_time)
            binding.tvMatchFormError.isVisible = true
            return
        }
        val save = dialog.getButton(DialogInterface.BUTTON_POSITIVE)
        save.isEnabled = false
        val pitch = binding.etMatchPitch.text?.toString().orEmpty()
        val repository = (requireActivity().application as TurniejMobilnyApp).container.tournamentRepository

        lifecycleScope.launch {
            val result = if (editMatchId == null) {
                repository.addMatch(
                    homeTeamId = selectedHomeTeamId,
                    awayTeamId = selectedAwayTeamId,
                    startTimeEpochMillis = startMillis,
                    pitch = pitch
                )
            } else {
                repository.updateMatchMetadata(
                    matchId = editMatchId,
                    homeTeamId = selectedHomeTeamId,
                    awayTeamId = selectedAwayTeamId,
                    startTimeEpochMillis = startMillis,
                    pitch = pitch
                )
            }

            if (_binding == null) return@launch
            when (result) {
                is OperationResult.Success -> dismissAllowingStateLoss()
                is OperationResult.Error -> {
                    save.isEnabled = true
                    binding.tvMatchFormError.text = result.message
                    binding.tvMatchFormError.isVisible = true
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_HOME_TEAM_ID, selectedHomeTeamId)
        outState.putLong(KEY_AWAY_TEAM_ID, selectedAwayTeamId)
        outState.putString(KEY_DATE_ISO, selectedDate.toString())
        outState.putInt(KEY_HOUR, selectedHour)
        outState.putInt(KEY_MINUTE, selectedMinute)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "MatchFormDialogFragment"
        private const val DATE_PICKER_TAG = "match_date_picker"
        private const val TIME_PICKER_TAG = "match_time_picker"
        private const val ARG_MATCH_ID = "arg_match_id"
        private const val ARG_HOME_TEAM_ID = "arg_home_team_id"
        private const val ARG_AWAY_TEAM_ID = "arg_away_team_id"
        private const val ARG_START_TIME = "arg_start_time"
        private const val ARG_PITCH = "arg_pitch"

        private const val KEY_HOME_TEAM_ID = "key_home_team_id"
        private const val KEY_AWAY_TEAM_ID = "key_away_team_id"
        private const val KEY_DATE_ISO = "key_date_iso"
        private const val KEY_HOUR = "key_hour"
        private const val KEY_MINUTE = "key_minute"

        fun newCreateInstance(): MatchFormDialogFragment =
            MatchFormDialogFragment().apply {
                arguments = Bundle()
            }

        fun newEditInstance(match: Match): MatchFormDialogFragment =
            MatchFormDialogFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_MATCH_ID, match.id)
                    putLong(ARG_HOME_TEAM_ID, match.homeTeamId)
                    putLong(ARG_AWAY_TEAM_ID, match.awayTeamId)
                    putLong(ARG_START_TIME, match.startTimeEpochMillis)
                    putString(ARG_PITCH, match.pitch)
                }
            }
    }
}
