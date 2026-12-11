package com.tyshko.rysporty.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.event.comments.CommentsScreen
import com.tyshko.rysporty.feature.event.details.EventDetailsScreen
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.commentsViewModel
import com.tyshko.rysporty.testing.eventDetailsViewModel
import com.tyshko.rysporty.ui.str
import com.tyshko.rysporty.ui.theme.RYSportyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EventScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setDetails(useCases: TestUseCases, onEdit: (Long) -> Unit = {}) {
        val viewModel = useCases.eventDetailsViewModel(eventId = 1)
        composeRule.setContent {
            RYSportyTheme {
                EventDetailsScreen(
                    onBack = {},
                    onEdit = onEdit,
                    onComments = {},
                    onUserClick = {},
                    viewModel = viewModel
                )
            }
        }
    }

    @Test
    fun details_participantCanJoinAndLeave() {
        val useCases = TestUseCases().apply { events.details[1] = TestData.details(id = 1, title = "Ранкова пробіжка") }
        setDetails(useCases)

        composeRule.onNodeWithText("Ранкова пробіжка").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.event_join)).performClick()

        composeRule.onNodeWithText(str(R.string.event_leave)).assertIsDisplayed()
        assertEquals(1, useCases.events.joinCalls)
    }

    @Test
    fun details_organizerSeesEditInMenu() {
        var editedId: Long? = null
        val useCases = TestUseCases().apply {
            events.details[1] = TestData.details(id = 1, isCreator = true, isJoined = true)
        }
        setDetails(useCases, onEdit = { editedId = it })

        composeRule.onNodeWithContentDescription(str(R.string.action_more)).performClick()
        composeRule.onNodeWithText(str(R.string.event_cancel)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.event_report)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.event_edit)).performClick()

        assertEquals(1L, editedId)
        // The organizer can't leave, only cancel
        composeRule.onNodeWithText(str(R.string.event_leave)).assertDoesNotExist()
    }

    @Test
    fun details_reportIsSentFromSheet() {
        val useCases = TestUseCases().apply { events.details[1] = TestData.details(id = 1) }
        setDetails(useCases)

        composeRule.onNodeWithContentDescription(str(R.string.action_more)).performClick()
        composeRule.onNodeWithText(str(R.string.event_report)).performClick()
        composeRule.onNodeWithText(str(R.string.report_unsafe_location)).performClick()
        composeRule.onNodeWithText(str(R.string.action_send)).performClick()

        composeRule.waitUntil(timeoutMillis = 3_000) { useCases.events.reports.isNotEmpty() }
        assertEquals("UNSAFE_LOCATION", useCases.events.reports.single().second.reason.name)
    }

    @Test
    fun comments_newCommentAppearsInList() {
        val useCases = TestUseCases().apply { comments.comments += TestData.comment(id = 1, content = "Буду!") }
        val viewModel = useCases.commentsViewModel(eventId = 1)
        composeRule.setContent {
            RYSportyTheme { CommentsScreen(onBack = {}, onUserClick = {}, viewModel = viewModel) }
        }

        composeRule.onNodeWithText("Буду!").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.comments_hint)).performTextInput("Візьму воду")
        composeRule.onNodeWithContentDescription(str(R.string.action_send)).performClick()

        composeRule.onNodeWithText("Візьму воду").assertIsDisplayed()
    }
}
