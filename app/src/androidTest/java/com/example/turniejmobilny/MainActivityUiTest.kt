package com.example.turniejmobilny

import android.content.Context
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.PerformException
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.turniejmobilny.data.local.TournamentDatabase
import com.example.turniejmobilny.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityUiTest {

    @Before
    fun clearDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking(Dispatchers.IO) {
            TournamentDatabase.getInstance(context).clearAllTables()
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
