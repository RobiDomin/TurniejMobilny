package com.example.turniejmobilny

import android.content.res.Configuration
import android.view.View
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.PerformException
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.turniejmobilny.ui.MainActivity
import com.example.turniejmobilny.ui.settings.SettingsActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityUiTest {

    @Before
    fun clearDatabase() {
        val app = ApplicationProvider.getApplicationContext<TurniejMobilnyApp>()
        runBlocking(Dispatchers.IO) {
            app.container.database.clearAllTables()
        }
    }

    @Test
    fun loadDemoDataAndNavigateAllBottomTabs() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(isRoot()).perform(waitForView(withId(R.id.btnLoadDemo)))
            onView(withId(R.id.btnLoadDemo)).perform(click())

            onView(isRoot()).perform(waitForView(allOf(withId(R.id.tvTournamentName), withText("Puchar Miasta"))))
            onView(withId(R.id.tvTournamentName)).check(matches(isDisplayed()))

            onView(withId(R.id.nav_teams)).perform(click())
            onView(isRoot()).perform(waitForView(withText("FC Tychy")))
            onView(withText("FC Tychy")).check(matches(isDisplayed()))

            onView(withId(R.id.nav_schedule)).perform(click())
            onView(isRoot()).perform(waitForView(withText("Boisko A")))

            onView(withId(R.id.nav_standings)).perform(click())
            onView(isRoot()).perform(waitForView(withId(R.id.tvLeaderName)))
            onView(withId(R.id.tvLeaderName)).check(matches(withText("FC Tychy")))
            pressBack()
            onView(isRoot()).perform(waitForView(withId(R.id.tvTournamentName)))
        }
    }

    @Test
    fun keepsTournamentAndTeamFormDraftsAfterRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(isRoot()).perform(waitForView(withId(R.id.btnCreateTournament)))
            onView(withId(R.id.btnCreateTournament)).perform(click())
            onView(withId(R.id.etTournamentName)).perform(replaceText("Liga audytowa"))
            scenario.recreate()
            onView(withId(R.id.etTournamentName)).check(matches(withText("Liga audytowa")))
            onView(withId(android.R.id.button1)).perform(click())
            onView(isRoot()).perform(waitForView(allOf(withId(R.id.tvTournamentName), withText("Liga audytowa"))))

            onView(withId(R.id.nav_teams)).perform(click())
            onView(isRoot()).perform(waitForView(withId(R.id.fabAddTeam)))
            onView(withId(R.id.fabAddTeam)).perform(click())
            onView(withId(R.id.etTeamName)).perform(replaceText("Drużyna z formularza"))
            scenario.recreate()
            onView(withId(R.id.etTeamName)).check(matches(withText("Drużyna z formularza")))
            onView(withId(android.R.id.button1)).perform(click())
            onView(isRoot()).perform(waitForView(withText("Drużyna z formularza")))
        }
    }

    @Test
    fun keepsSettingsDraftAndOverwriteConfirmationAfterRecreation() {
        val app = ApplicationProvider.getApplicationContext<TurniejMobilnyApp>()
        val repository = app.container.tournamentRepository
        runBlocking { repository.createTournament("Liga w bazie", "Piłka nożna", "2026-07-01") }
        ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
            onView(isRoot()).perform(waitForView(withId(R.id.etTournamentName)))
            onView(withId(R.id.etTournamentName)).perform(replaceText("Niezapisana nazwa"))
            scenario.recreate()
            onView(withId(R.id.etTournamentName)).check(matches(withText("Niezapisana nazwa")))
            scenario.onActivity { it.findViewById<View>(R.id.btnLoadDemo).performClick() }
            onView(withText(R.string.settings_overwrite_title)).inRoot(isDialog()).check(matches(isDisplayed()))
            scenario.recreate()
            onView(withText(R.string.settings_overwrite_title)).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click())
        }
        assertEquals("Liga w bazie", runBlocking { repository.observeTournament().first()?.name })
    }

    @Test
    fun standingsLeaderTextHasReadableContrastInBothThemes() {
        val app = ApplicationProvider.getApplicationContext<TurniejMobilnyApp>()
        for (night in listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES)) {
            val config = Configuration(app.resources.configuration).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
            }
            val context = app.createConfigurationContext(config)
            val contrast = ColorUtils.calculateContrast(
                context.getColor(R.color.leader_gold), context.getColor(R.color.leader_card_bg)
            )
            assertTrue("Leader position contrast: $contrast", contrast >= 4.5)
        }
    }

    private fun waitForView(viewMatcher: Matcher<View>, timeoutMillis: Long = 5_000L): ViewAction {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View> = isRoot()
            override fun getDescription(): String = "Wait up to $timeoutMillis ms for view $viewMatcher"

            override fun perform(uiController: UiController, view: View) {
                uiController.loopMainThreadUntilIdle()
                val endTime = System.currentTimeMillis() + timeoutMillis
                while (System.currentTimeMillis() < endTime) {
                    if (findMatchingView(view, viewMatcher) != null) {
                        return
                    }
                    uiController.loopMainThreadForAtLeast(50L)
                }
                throw PerformException.Builder()
                    .withActionDescription(description)
                    .withViewDescription(view.toString())
                    .withCause(AssertionError("View did not appear within $timeoutMillis ms: $viewMatcher"))
                    .build()
            }

            private fun findMatchingView(root: View, matcher: Matcher<View>): View? {
                if (matcher.matches(root) && root.isShown) return root
                if (root is android.view.ViewGroup) {
                    for (i in 0 until root.childCount) {
                        findMatchingView(root.getChildAt(i), matcher)?.let { return it }
                    }
                }
                return null
            }
        }
    }
}
