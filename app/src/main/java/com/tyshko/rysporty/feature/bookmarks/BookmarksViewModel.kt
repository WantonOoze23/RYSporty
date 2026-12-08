package com.tyshko.rysporty.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.usecase.event.GetBookmarksUseCase
import com.tyshko.domain.usecase.event.JoinEventUseCase
import com.tyshko.domain.usecase.event.ObserveBookmarksUseCase
import com.tyshko.domain.usecase.event.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookmarksUiState(
    val events: List<EventCard> = emptyList(),
    val isRefreshing: Boolean = false,
    val message: DomainError? = null
)

class BookmarksViewModel(
    observeBookmarks: ObserveBookmarksUseCase,
    private val getBookmarks: GetBookmarksUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
    private val joinEvent: JoinEventUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(BookmarksUiState())
    val state: StateFlow<BookmarksUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeBookmarks().collect { events -> _state.update { it.copy(events = events) } }
        }
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val result = getBookmarks()
            _state.update {
                it.copy(isRefreshing = false, message = (result as? AppResult.Failure)?.error)
            }
        }
    }

    fun onBookmark(event: EventCard) = launchAction { toggleBookmark(event.id, event.isBookmarked) }

    fun onJoin(event: EventCard) = launchAction { joinEvent(event.id) }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    private fun launchAction(action: suspend () -> AppResult<*>) {
        viewModelScope.launch {
            val result = action()
            if (result is AppResult.Failure) _state.update { it.copy(message = result.error) }
        }
    }
}
