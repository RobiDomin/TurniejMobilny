package com.example.turniejmobilny.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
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
import com.example.turniejmobilny.backup.TournamentBackup
import com.example.turniejmobilny.data.preferences.ThemeMode
import com.example.turniejmobilny.databinding.ActivitySettingsBinding
import com.example.turniejmobilny.domain.model.OperationResult
import com.example.turniejmobilny.util.simpleFactory
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private var lastLoadedTournamentId: Long? = null
    private var isUpdatingThemeToggle = false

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
        lifecycleScope.launch {
            when (val jsonResult = viewModel.generateBackupJson()) {
                is OperationResult.Error -> {
                    showErrorDialog(getString(R.string.error_generic_title), jsonResult.message)
                }
                is OperationResult.Success -> {
                    try {
                        contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(jsonResult.data.toByteArray(Charsets.UTF_8))
                        } ?: throw IllegalStateException("Brak dostępu do strumienia zapisu.")
                        Snackbar.make(binding.root, R.string.settings_export_success, Snackbar.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        showErrorDialog(
                            getString(R.string.error_generic_title),
                            getString(R.string.settings_file_write_error)
                        )
                    }
                }
            }
        }
    }

    private val openBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        try {
            val content = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            } ?: throw IllegalStateException("Brak dostępu do strumienia odczytu.")
            viewModel.processImportedJson(content)
        } catch (_: Exception) {
            showErrorDialog(
                getString(R.string.settings_import_error_title),
                getString(R.string.settings_file_read_error)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupToolbar()
        setupInteractions()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { renderState(it) }
                }
                launch {
                    viewModel.events.collect { handleEvent(it) }
                }
            }
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
            val bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.settingsRoot.updatePadding(left = bars.left, right = bars.right)
            binding.appBarLayout.updatePadding(top = bars.top)
            binding.settingsScroll.updatePadding(bottom = bars.bottom)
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
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.match_form_pick_date))
                .build()
            picker.addOnPositiveButtonClickListener { millis ->
                val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                binding.etTournamentDate.setText(date.toString())
            }
            picker.show(supportFragmentManager, "settings_date_picker")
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
                createBackupLauncher.launch("turniej_mobilny_backup.json")
            }
        }

        binding.btnImportJson.setOnClickListener {
            openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        }

        binding.btnShareStandings.setOnClickListener { viewModel.shareStandings() }
        binding.btnShareSchedule.setOnClickListener { viewModel.shareSchedule() }
        binding.btnLoadDemo.setOnClickListener { viewModel.requestLoadDemoData() }
    }

    private fun renderState(state: SettingsUiState) {
        val tournament = state.tournament
        val hasTournament = tournament != null
        binding.tvNoTournamentHint.isVisible = !hasTournament
        binding.layoutTournamentFields.isVisible = hasTournament
        binding.btnExportJson.isEnabled = hasTournament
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
            SettingsEvent.ConfirmOverwriteWithDemo ->
                confirmOverwriteDemo()
            is SettingsEvent.ConfirmOverwriteWithBackup ->
                confirmOverwriteBackup(event.backup)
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

    private fun confirmOverwriteDemo() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.settings_overwrite_title)
            .setMessage(R.string.settings_overwrite_demo_message)
            .setPositiveButton(R.string.action_confirm) { _, _ ->
                lastLoadedTournamentId = null
                viewModel.confirmLoadDemoData()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun confirmOverwriteBackup(backup: TournamentBackup) {
        val message = getString(
            R.string.settings_overwrite_import_message,
            backup.tournament.name,
            backup.teams.size,
            backup.matches.size
        )
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.settings_overwrite_title)
            .setMessage(message)
            .setPositiveButton(R.string.action_confirm) { _, _ ->
                lastLoadedTournamentId = null
                viewModel.confirmImportBackup(backup)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun showErrorDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
