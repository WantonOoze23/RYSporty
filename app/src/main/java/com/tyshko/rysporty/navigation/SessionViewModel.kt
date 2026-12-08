package com.tyshko.rysporty.navigation

import androidx.lifecycle.ViewModel
import com.tyshko.domain.usecase.auth.ObserveAuthStateUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan

/** Emits when an active session ends: logout or a refresh token rejected by the server. */
class SessionViewModel(observeAuthState: ObserveAuthStateUseCase) : ViewModel() {

    val sessionEnded: Flow<Unit> = observeAuthState()
        .map { it != null }
        .distinctUntilChanged()
        .scan(false to false) { (_, previous), current -> previous to current }
        .filter { (wasLoggedIn, isLoggedIn) -> wasLoggedIn && !isLoggedIn }
        .map { }
}
