package com.tyshko.rysporty.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.friends.FriendsScreen
import com.tyshko.rysporty.feature.profile.view.ProfileScreen
import com.tyshko.rysporty.testing.FakeAuthRepository
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.friendsViewModel
import com.tyshko.rysporty.testing.profileViewModel
import com.tyshko.rysporty.ui.str
import com.tyshko.rysporty.ui.theme.RYSportyTheme
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SocialScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun ownProfile_showsStats_andLogsOutAfterConfirmation() {
        val useCases = TestUseCases(auth = FakeAuthRepository(AuthSession(1)))
        val viewModel = useCases.profileViewModel()
        composeRule.setContent {
            RYSportyTheme {
                ProfileScreen(onBack = null, onEventClick = {}, onEditProfile = {}, onFriends = {}, onReviews = {}, viewModel = viewModel)
            }
        }

        composeRule.onNodeWithText("Олена Тренерка").assertIsDisplayed()
        composeRule.onNodeWithText("@olena", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.profile_created)).assertIsDisplayed()

        composeRule.onNodeWithContentDescription(str(R.string.profile_logout)).performClick()
        composeRule.onNodeWithText(str(R.string.profile_logout_confirm)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.profile_logout)).performClick()

        composeRule.waitUntil(timeoutMillis = 3_000) { useCases.auth.session.value == null }
        assertNull(useCases.auth.session.value)
    }

    @Test
    fun otherProfile_friendRequestChangesButton() {
        val useCases = TestUseCases().apply {
            users.otherProfiles[5] = TestData.profile(id = 5, relation = RelationStatus.NONE, nickname = "bohdan")
        }
        val viewModel = useCases.profileViewModel(userId = 5)
        composeRule.setContent {
            RYSportyTheme {
                ProfileScreen(onBack = {}, onEventClick = {}, onEditProfile = {}, onFriends = {}, onReviews = {}, viewModel = viewModel)
            }
        }

        composeRule.onNodeWithText(str(R.string.profile_logout)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.profile_add_friend)).performClick()

        composeRule.onNodeWithText(str(R.string.profile_request_sent)).assertIsDisplayed()
    }

    @Test
    fun friends_incomingRequestCanBeAccepted() {
        val useCases = TestUseCases().apply {
            friends.addIncoming(id = 7, user = TestData.user(id = 3, firstName = "Дарина", lastName = "Спортивна"))
        }
        val viewModel = useCases.friendsViewModel()
        composeRule.setContent {
            RYSportyTheme { FriendsScreen(onBack = {}, onUserClick = {}, viewModel = viewModel) }
        }

        composeRule.onNodeWithText(str(R.string.friends_empty)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.friends_tab_requests)).performClick()
        composeRule.onNodeWithText("Дарина Спортивна").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.friends_accept)).performClick()

        composeRule.onNodeWithText(str(R.string.friends_accept)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.friends_tab_friends)).performClick()
        composeRule.onNodeWithText("Дарина Спортивна").assertIsDisplayed()
    }
}
