package com.tyshko.rysporty.feature.landing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.usecase.auth.ObserveAuthStateUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class LandingState {
    /** Logo animation is playing. */
    INTRO,

    /** No session: show "Log in" / "Sign up". */
    SHOW_ACTIONS,

    /** Session exists: go straight to the feed. */
    GO_TO_MAIN
}

class LandingViewModel(
    private val observeAuthState: ObserveAuthStateUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LandingState.INTRO)
    val state: StateFlow<LandingState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val session = async { observeAuthState().first() }
            // The intro is shown in full even if the session is read instantly
            delay(INTRO_DURATION_MS)
            _state.value = if (session.await() != null) LandingState.GO_TO_MAIN else LandingState.SHOW_ACTIONS
        }
    }

    private companion object {
        const val INTRO_DURATION_MS = 2_000L
    }
}
