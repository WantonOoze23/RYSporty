package com.tyshko.rysporty.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.material3.Text
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.rysporty.R
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.ui.components.ErrorView
import com.tyshko.rysporty.ui.components.EventCardItem
import com.tyshko.rysporty.ui.components.RatingInput
import com.tyshko.rysporty.ui.theme.RYSportyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun eventCard_showsInfo_andReportsClicks() {
        var opened = false
        var joined = false
        var bookmarked = false
        composeRule.setContent {
            RYSportyTheme {
                EventCardItem(
                    event = TestData.card(title = "Ранкова пробіжка"),
                    onClick = { opened = true },
                    onJoin = { joined = true },
                    onBookmark = { bookmarked = true }
                )
            }
        }

        composeRule.onNodeWithText("Ранкова пробіжка").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.sport_running)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.event_participants, 3, 10)).assertIsDisplayed()

        composeRule.onNodeWithText(str(R.string.event_join)).performClick()
        composeRule.onNodeWithContentDescription(str(R.string.event_bookmark)).performClick()
        composeRule.onNodeWithText("Ранкова пробіжка").performClick()

        assertTrue(joined)
        assertTrue(bookmarked)
        assertTrue(opened)
    }

    @Test
    fun eventCard_joinedAndFullStates_hideJoinButton() {
        composeRule.setContent {
            RYSportyTheme {
                androidx.compose.foundation.layout.Column {
                    EventCardItem(event = TestData.card(id = 1, isJoined = true), onClick = {}, onJoin = {})
                    EventCardItem(event = TestData.card(id = 2, status = EventStatus.FULL), onClick = {}, onJoin = {})
                }
            }
        }

        composeRule.onNodeWithText(str(R.string.event_joined)).assertIsDisplayed()
        // Full event: status pill + text instead of the button
        composeRule.onAllNodesWithText(str(R.string.event_no_spots)).assertCountEquals(2)
        composeRule.onNodeWithText(str(R.string.event_join)).assertDoesNotExist()
    }

    @Test
    fun errorView_retryCallsBack() {
        var retried = false
        composeRule.setContent {
            RYSportyTheme { ErrorView(DomainError.Network, onRetry = { retried = true }) }
        }

        composeRule.onNodeWithText(str(R.string.error_network)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.action_retry)).performClick()

        assertTrue(retried)
    }

    @Test
    fun ratingInput_selectsTappedStar() {
        var selected = 0
        composeRule.setContent {
            RYSportyTheme {
                var rating by remember { mutableIntStateOf(1) }
                RatingInput(rating = rating, onRatingChange = { rating = it; selected = it })
                Text("rating=$rating")
            }
        }

        composeRule.onNodeWithContentDescription("4").performClick()

        composeRule.onNodeWithText("rating=4").assertIsDisplayed()
        assertEquals(4, selected)
    }
}
