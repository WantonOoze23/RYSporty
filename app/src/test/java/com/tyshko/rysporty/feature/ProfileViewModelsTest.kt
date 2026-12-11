package com.tyshko.rysporty.feature

import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.feature.profile.edit.EditProfileViewModel
import com.tyshko.rysporty.testing.FakeAuthRepository
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.profileViewModel
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class ProfileViewModelsTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val useCases = TestUseCases(auth = FakeAuthRepository(AuthSession(1))).apply {
        events.userEvents = mapOf(
            UserEventsType.CREATED to listOf(TestData.card(id = 1)),
            UserEventsType.PARTICIPATED to listOf(TestData.card(id = 2), TestData.card(id = 3))
        )
    }

    @Test
    fun `own profile shows the cached profile and both event lists`() = runTest {
        val viewModel = useCases.profileViewModel()

        val state = viewModel.state.value
        assertTrue(state.isOwnProfile)
        assertEquals("olena", state.profile?.nickname)
        assertEquals(1, state.createdEvents.size)
        assertEquals(2, state.participatedEvents.size)
    }

    @Test
    fun `tab switch only changes the selected list`() = runTest {
        val viewModel = useCases.profileViewModel()

        viewModel.selectTab(UserEventsType.PARTICIPATED)

        assertEquals(UserEventsType.PARTICIPATED, viewModel.state.value.selectedTab)
    }

    @Test
    fun `friend button sends a request to a stranger`() = runTest {
        useCases.users.otherProfiles[5] = TestData.profile(id = 5, relation = RelationStatus.NONE, nickname = "bohdan")
        val viewModel = useCases.profileViewModel(userId = 5)

        viewModel.onFriendAction()

        assertEquals(RelationStatus.REQUEST_SENT, viewModel.state.value.profile?.relation)
    }

    @Test
    fun `friend button accepts an incoming request`() = runTest {
        useCases.users.otherProfiles[5] = TestData.profile(id = 5, relation = RelationStatus.REQUEST_RECEIVED, friendshipId = 9)
        useCases.friends.addIncoming(id = 9, user = TestData.user(id = 5))
        val viewModel = useCases.profileViewModel(userId = 5)

        viewModel.onFriendAction()

        assertEquals(RelationStatus.FRIENDS, viewModel.state.value.profile?.relation)
        assertEquals(listOf(5L), useCases.friends.friends.map { it.id })
    }

    @Test
    fun `logout ends the session`() = runTest {
        val viewModel = useCases.profileViewModel()

        viewModel.logout()

        assertNull(useCases.auth.session.value)
    }

    // Edit profile

    private fun editViewModel() = EditProfileViewModel(
        getMyProfile = useCases.getMyProfile,
        updateProfile = useCases.updateProfile,
        uploadAvatar = useCases.uploadAvatar,
        deleteAvatar = useCases.deleteAvatar,
        imageFileReader = mockk(relaxed = true)
    )

    @Test
    fun `edit form is prefilled from the profile`() = runTest {
        val viewModel = editViewModel()

        assertEquals("Олена", viewModel.state.value.firstName)
        assertEquals(LocalDate.now().minusYears(25), viewModel.state.value.birthDate)
    }

    @Test
    fun `saving sends the new birth date`() = runTest {
        val viewModel = editViewModel()
        val newDate = LocalDate.now().minusYears(30)

        viewModel.onBirthDateChange(newDate)
        viewModel.save()

        assertEquals(newDate, useCases.users.lastUpdate?.birthDate)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `short nickname is rejected before the request`() = runTest {
        val viewModel = editViewModel()

        viewModel.onNicknameChange("ab")
        viewModel.save()

        assertEquals(ValidationReason.TOO_SHORT, viewModel.state.value.fieldErrors[FormField.NICKNAME])
        assertNull(useCases.users.lastUpdate)
    }

    @Test
    fun `avatar can be removed`() = runTest {
        useCases.users.remoteProfile = TestData.profile().copy(avatarUrl = "http://test/a.png")
        val viewModel = editViewModel()

        viewModel.onDeleteAvatar()

        assertNull(viewModel.state.value.avatarUrl)
    }
}
