package com.tyshko.rysporty.feature

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.bookmarks.BookmarksScreen
import com.tyshko.rysporty.feature.feed.FeedScreen
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.bookmarksViewModel
import com.tyshko.rysporty.testing.feedViewModel
import com.tyshko.rysporty.ui.str
import com.tyshko.rysporty.ui.theme.RYSportyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    // The feed asks for location on first launch; granting it keeps the system dialog away
    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    @Test
    fun feed_showsEvents_andOpensDetailsOnClick() {
        var openedId: Long? = null
        val useCases = TestUseCases().apply {
            events.remoteEvents = listOf(TestData.card(id = 1, title = "Ранкова пробіжка"), TestData.card(id = 2, title = "Велопробіжка"))
        }
        composeRule.setContent {
            RYSportyTheme { FeedScreen(onEventClick = { openedId = it }, viewModel = useCases.feedViewModel()) }
        }

        composeRule.onNodeWithText("Велопробіжка").assertIsDisplayed()
        composeRule.onNodeWithText("Ранкова пробіжка").performClick()

        assertEquals(1L, openedId)
    }

    @Test
    fun feed_join_marksCardAsJoined() {
        val useCases = TestUseCases().apply {
            events.remoteEvents = listOf(TestData.card(id = 1))
            events.details[1] = TestData.details(id = 1)
        }
        composeRule.setContent {
            RYSportyTheme { FeedScreen(onEventClick = {}, viewModel = useCases.feedViewModel()) }
        }

        composeRule.onNodeWithText(str(R.string.event_join)).performClick()

        composeRule.onNodeWithText(str(R.string.event_joined)).assertIsDisplayed()
        assertEquals(1, useCases.events.joinCalls)
    }

    @Test
    fun feed_empty_showsInvitationToCreate() {
        composeRule.setContent {
            RYSportyTheme { FeedScreen(onEventClick = {}, viewModel = TestUseCases().feedViewModel()) }
        }

        composeRule.onNodeWithText(str(R.string.feed_empty_title)).assertIsDisplayed()
    }

    @Test
    fun feed_filterButton_opensFilterSheet() {
        composeRule.setContent {
            RYSportyTheme { FeedScreen(onEventClick = {}, viewModel = TestUseCases().feedViewModel()) }
        }

        composeRule.onNodeWithContentDescription(str(R.string.feed_filters)).performClick()

        composeRule.onNodeWithText(str(R.string.filter_sport_type)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.action_apply)).assertIsDisplayed()
    }

    @Test
    fun bookmarks_empty_showsHint() {
        composeRule.setContent {
            RYSportyTheme { BookmarksScreen(onEventClick = {}, viewModel = TestUseCases().bookmarksViewModel()) }
        }

        composeRule.onNodeWithText(str(R.string.bookmarks_empty_title)).assertIsDisplayed()
    }
}
