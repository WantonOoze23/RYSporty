package com.tyshko.rysporty.feature

import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.feature.landing.LandingState
import com.tyshko.rysporty.navigation.SessionViewModel
import com.tyshko.rysporty.testing.FakeAuthRepository
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.landingViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LandingAndSessionViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `intro is shown for 2 seconds, then actions when logged out`() = runTest(mainRule.dispatcher) {
        val viewModel = TestUseCases(auth = FakeAuthRepository(initialSession = null)).landingViewModel()

        advanceTimeBy(1_999)
        assertEquals(LandingState.INTRO, viewModel.state.value)

        advanceTimeBy(2)
        runCurrent()
        assertEquals(LandingState.SHOW_ACTIONS, viewModel.state.value)
    }

    @Test
    fun `logged in user goes straight to main after intro`() = runTest(mainRule.dispatcher) {
        val viewModel = TestUseCases(auth = FakeAuthRepository(AuthSession(1))).landingViewModel()

        advanceTimeBy(2_001)
        runCurrent()
        assertEquals(LandingState.GO_TO_MAIN, viewModel.state.value)
    }

    @Test
    fun `session end is reported only on transition from logged in to logged out`() = runTest(mainRule.dispatcher) {
        val auth = FakeAuthRepository(initialSession = null)
        val viewModel = SessionViewModel(TestUseCases(auth = auth).observeAuthState)
        val events = mutableListOf<Unit>()
        backgroundScope.launch { viewModel.sessionEnded.collect { events += it } }
        runCurrent()
        assertEquals("No event while simply logged out", 0, events.size)

        auth.session.value = AuthSession(1)
        runCurrent()
        auth.session.value = null
        runCurrent()
        assertEquals(1, events.size)
    }
}
