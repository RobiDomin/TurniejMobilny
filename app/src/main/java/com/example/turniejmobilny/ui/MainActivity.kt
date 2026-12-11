package com.example.turniejmobilny.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.example.turniejmobilny.R
import com.example.turniejmobilny.databinding.ActivityMainBinding
import com.example.turniejmobilny.ui.home.HomeFragment
import com.example.turniejmobilny.ui.schedule.ScheduleFragment
import com.example.turniejmobilny.ui.settings.SettingsActivity
import com.example.turniejmobilny.ui.standings.StandingsFragment
import com.example.turniejmobilny.ui.teams.TeamsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedTabId: Int = R.id.nav_home
    private val returnToStart = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = navigateToTab(R.id.nav_home)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupToolbar()

        selectedTabId = savedInstanceState?.getInt(KEY_SELECTED_TAB, R.id.nav_home) ?: R.id.nav_home

        if (savedInstanceState == null) {
            showTabFragment(selectedTabId)
        } else {
            updateToolbarTitle(selectedTabId)
        }

        binding.bottomNav.selectedItemId = selectedTabId
        returnToStart.isEnabled = selectedTabId != R.id.nav_home
        onBackPressedDispatcher.addCallback(this, returnToStart)
        binding.bottomNav.setOnItemSelectedListener { item ->
            if (selectedTabId != item.itemId || supportFragmentManager.findFragmentById(R.id.fragmentContainer) == null) {
                selectedTabId = item.itemId
                returnToStart.isEnabled = selectedTabId != R.id.nav_home
                showTabFragment(item.itemId)
            }
            true
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SELECTED_TAB, selectedTabId)
    }

    fun navigateToTab(menuItemId: Int) {
        if (binding.bottomNav.selectedItemId != menuItemId) {
            binding.bottomNav.selectedItemId = menuItemId
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, windowInsets ->
            val bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.mainRoot.updatePadding(left = bars.left, right = bars.right)
            binding.appBarLayout.updatePadding(top = bars.top)
            binding.bottomNav.updatePadding(bottom = bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_settings) {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            } else {
                false
            }
        }
    }

    private fun showTabFragment(tabId: Int) {
        val tag = "tab_$tabId"
        val fragment: Fragment = supportFragmentManager.findFragmentByTag(tag) ?: when (tabId) {
            R.id.nav_home -> HomeFragment()
            R.id.nav_teams -> TeamsFragment()
            R.id.nav_schedule -> ScheduleFragment()
            R.id.nav_standings -> StandingsFragment()
            else -> HomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()

        updateToolbarTitle(tabId)
    }

    private fun updateToolbarTitle(tabId: Int) {
        val subtitle = when (tabId) {
            R.id.nav_home -> getString(R.string.nav_home)
            R.id.nav_teams -> getString(R.string.nav_teams)
            R.id.nav_schedule -> getString(R.string.nav_schedule)
            R.id.nav_standings -> getString(R.string.nav_standings)
            else -> ""
        }
        binding.toolbar.title = getString(R.string.app_name)
        binding.toolbar.subtitle = subtitle
    }

    companion object {
        private const val KEY_SELECTED_TAB = "selected_tab_id"
    }
}
