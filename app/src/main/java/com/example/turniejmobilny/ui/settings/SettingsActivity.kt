package com.example.turniejmobilny.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.turniejmobilny.R
import com.example.turniejmobilny.TurniejMobilnyApp
import com.example.turniejmobilny.data.preferences.ThemeMode
import com.example.turniejmobilny.databinding.ActivitySettingsBinding
import com.example.turniejmobilny.domain.validation.TournamentValidator
import com.example.turniejmobilny.util.simpleFactory
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private var lastLoadedTournamentId: Long? = null
    private var isUpdatingThemeToggle = false
    private var overwriteDialog: AlertDialog? = null

    private val viewModel: SettingsViewModel by viewModels {
        val container = (application as TurniejMobilnyApp).container
        container.simpleFactory {
            SettingsViewModel(container.tournamentRepository, container.themePreferences)
        }
    }

    private val createBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val resolver = applicationContext.contentResolver
        viewModel.exportBackup { resolver.openOutputStream(uri, "wt") }
    }

    private val openBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val resolver = applicationContext.contentResolver
        viewModel.readBackup { resolver.openInputStream(uri) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lastLoadedTournamentId = savedInstanceState?.getLong(KEY_FORM_TOURNAMENT_ID)?.takeIf { it > 0L }

        applyWindowInsets()
        setupToolbar()
        setupInteractions()
        @Suppress("UNCHECKED_CAST")
        (supportFragmentManager.findFragmentByTag(DATE_PICKER_TAG) as? MaterialDatePicker<Long>)
            ?.let(::bindDatePicker)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    combine(viewModel.uiState, viewModel.busy) { state, busy -> state to busy }
                        .collect { (state, busy) -> renderState(state, busy) }
                }
                launch {
                    viewModel.pendingOverwrite.collect { showOverwriteConfirmation(it) }
                }
                launch {
                    viewModel.events.collect { handleEvent(it) }
                }
            }
        }
        if (savedInstanceState == null && intent.getBooleanExtra(EXTRA_EXPORT_BACKUP, false)) {
            createBackupLauncher.launch(BACKUP_FILENAME)
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
            val bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.settingsRoot.updatePadding(left = bars.left, right = bars.right)
            binding.appBarLayout.updatePadding(top = bars.top)
            val bottom = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()).bottom
            binding.settingsScroll.updatePadding(bottom = bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back_24)
        binding.toolbar.setNavigationContentDescription(R.string.action_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupInteractions() {
        binding.etTournamentDate.setOnClickListener {
            val date = binding.etTournamentDate.text.toString().trim()
                .takeIf(TournamentValidator::isValidIsoDate)?.let(LocalDate::parse) ?: LocalDate.now()
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.match_form_pick_date))
                .setSelection(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build()
            bindDatePicker(picker)
            picker.showNow(supportFragmentManager, DATE_PICKER_TAG)
        }

        binding.btnSaveTournament.setOnClickListener {
            val name = binding.etTournamentName.text?.toString().orEmpty()
            val discipline = binding.etTournamentDiscipline.text?.toString().orEmpty()
            val dateIso = binding.etTournamentDate.text?.toString().orEmpty()
            val duration = binding.etTournamentDuration.text?.toString()?.trim()?.toIntOrNull() ?: -1
            viewModel.saveTournament(name, discipline, dateIso, duration)
        }

        binding.toggleTheme.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked || isUpdatingThemeToggle) return@addOnButtonCheckedListener
            val mode = when (checkedId) {
                R.id.btnThemeLight -> ThemeMode.LIGHT
                R.id.btnThemeDark -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
            viewModel.setThemeMode(mode)
        }

        binding.btnExportJson.setOnClickListener {
            if (viewModel.uiState.value.tournament == null) {
                Snackbar.make(binding.root, R.string.error_no_data_to_share, Snackbar.LENGTH_SHORT).show()
            } else {
                createBackupLauncher.launch(BACKUP_FILENAME)
            }
        }

        binding.btnImportJson.setOnClickListener {
            openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        }

        binding.btnShareStandings.setOnClickListener { viewModel.shareStandings() }
        binding.btnShareSchedule.setOnClickListener { viewModel.shareSchedule() }
        binding.btnLoadDemo.setOnClickListener { viewModel.requestLoadDemoData() }
    }

    private fun bindDatePicker(picker: MaterialDatePicker<Long>) {
        picker.clearOnPositiveButtonClickListeners()
        picker.addOnPositiveButtonClickListener { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            binding.etTournamentDate.setText(date.toString())
        }
    }

    private fun renderState(state: SettingsUiState, busy: Boolean) {
        val tournament = state.tournament
        val hasTournament = tournament != null
        binding.tvNoTournamentHint.isVisible = !hasTournament
        binding.layoutTournamentFields.isVisible = hasTournament
        binding.btnExportJson.isEnabled = hasTournament && !busy
        binding.btnImportJson.isEnabled = !busy
        binding.btnLoadDemo.isEnabled = !busy
        binding.btnSaveTournament.isEnabled = hasTournament && !busy
        binding.btnShareStandings.isEnabled = hasTournament
        binding.btnShareSchedule.isEnabled = hasTournament

        if (tournament != null && lastLoadedTournamentId != tournament.id) {
            lastLoadedTournamentId = tournament.id
            binding.etTournamentName.setText(tournament.name)
            binding.etTournamentDiscipline.setText(tournament.discipline)
            binding.etTournamentDate.setText(tournament.dateIso)
            binding.etTournamentDuration.setText(
                String.format(java.util.Locale.getDefault(), "%d", tournament.matchDurationMinutes)
            )
        } else if (tournament == null) {
            lastLoadedTournamentId = null
        }

        val targetButtonId = when (state.themeMode) {
            ThemeMode.SYSTEM -> R.id.btnThemeSystem
            ThemeMode.LIGHT -> R.id.btnThemeLight
            ThemeMode.DARK -> R.id.btnThemeDark
        }
        if (binding.toggleTheme.checkedButtonId != targetButtonId) {
            isUpdatingThemeToggle = true
            binding.toggleTheme.check(targetButtonId)
            isUpdatingThemeToggle = false
        }
    }

    private fun handleEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.ShowMessage ->
                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
            is SettingsEvent.ShowErrorDialog ->
                showErrorDialog(event.title, event.message)
            is SettingsEvent.ShareText -> {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, event.subject)
                    putExtra(Intent.EXTRA_TEXT, event.text)
                }
                startActivity(Intent.createChooser(intent, getString(R.string.share_chooser_title)))
            }
        }
    }

    private fun showOverwriteConfirmation(pending: PendingOverwrite?) {
        if (pending == null) {
            overwriteDialog?.dismiss()
            overwriteDialog = null
            return
        }
        if (overwriteDialog?.isShowing == true) return
        val message = when (pending) {
            PendingOverwrite.Demo -> getString(R.string.settings_overwrite_demo_message)
            is PendingOverwrite.Backup -> getString(
                R.string.settings_overwrite_import_message,
                pending.data.tournament.name,
                pending.data.teams.size,
                pending.data.matches.size
            )
        }
        overwriteDialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.settings_overwrite_title)
            .setMessage(message)
            .setPositiveButton(R.string.action_confirm) { _, _ -> viewModel.finishOverwrite(true) }
            .setNegativeButton(R.string.action_cancel) { _, _ -> viewModel.finishOverwrite(false) }
            .setOnCancelListener { viewModel.finishOverwrite(false) }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        lastLoadedTournamentId?.let { outState.putLong(KEY_FORM_TOURNAMENT_ID, it) }
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        overwriteDialog?.dismiss()
        super.onDestroy()
    }

    private fun showErrorDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
    companion object {
        const val EXTRA_EXPORT_BACKUP = "extra_export_backup"
        private const val BACKUP_FILENAME = "turniej_mobilny_backup.json"
        private const val KEY_FORM_TOURNAMENT_ID = "form_tournament_id"
        private const val DATE_PICKER_TAG = "settings_date_picker"
    }
}
