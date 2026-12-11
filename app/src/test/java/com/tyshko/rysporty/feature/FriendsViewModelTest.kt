package com.tyshko.rysporty.feature

import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.friendsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FriendsViewModelTest {

    // Standard dispatcher: the search debounce needs controllable virtual time
    @get:Rule
    val mainRule = MainDispatcherRule(StandardTestDispatcher())

    private val useCases = TestUseCases().apply {
        friends.friends += TestData.user(id = 2, firstName = "Богдан")
        friends.addIncoming(id = 7, user = TestData.user(id = 3, firstName = "Дарина"))
        users.searchResults = listOf(TestData.user(id = 4, firstName = "Віктор", nickname = "viktor"))
    }

    @Test
    fun `friends and requests are loaded on start`() = runTest(mainRule.dispatcher) {
        val viewModel = useCases.friendsViewModel()
        runCurrent()

        assertEquals(listOf(2L), viewModel.state.value.friends.map { it.id })
        assertEquals(listOf(7L), viewModel.state.value.requests.incoming.map { it.id })
    }

    @Test
    fun `accepting a request moves the user to friends`() = runTest(mainRule.dispatcher) {
        val viewModel = useCases.friendsViewModel()
        runCurrent()

        viewModel.accept(requestId = 7)
        runCurrent()

        assertTrue(viewModel.state.value.requests.incoming.isEmpty())
        assertEquals(setOf(2L, 3L), viewModel.state.value.friends.map { it.id }.toSet())
    }

    @Test
    fun `search waits for the user to stop typing`() = runTest(mainRule.dispatcher) {
        val viewModel = useCases.friendsViewModel()
        runCurrent()
        useCases.users.searchQueries.clear()

        viewModel.onQueryChange("vi")
        advanceTimeBy(200)
        viewModel.onQueryChange("vik")
        advanceTimeBy(401)
        runCurrent()

        assertEquals(listOf("vik"), useCases.users.searchQueries)
        assertEquals("viktor", viewModel.state.value.searchResults.single().nickname)
    }

    @Test
    fun `relation is derived from loaded lists and local actions`() = runTest(mainRule.dispatcher) {
        val viewModel = useCases.friendsViewModel()
        runCurrent()
        val stranger = TestData.user(id = 4)

        assertEquals(RelationStatus.FRIENDS, viewModel.relationOf(TestData.user(id = 2)))
        assertEquals(RelationStatus.REQUEST_RECEIVED, viewModel.relationOf(TestData.user(id = 3)))
        assertEquals(RelationStatus.NONE, viewModel.relationOf(stranger))

        viewModel.sendRequest(stranger)
        runCurrent()
        assertEquals(RelationStatus.REQUEST_SENT, viewModel.relationOf(stranger))
    }
}
