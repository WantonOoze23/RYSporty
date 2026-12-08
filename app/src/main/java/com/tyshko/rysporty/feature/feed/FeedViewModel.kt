package com.tyshko.rysporty.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.usecase.event.GetNearbyEventsUseCase
import com.tyshko.domain.usecase.event.JoinEventUseCase
import com.tyshko.domain.usecase.event.ObserveFeedUseCase
import com.tyshko.domain.usecase.event.ToggleBookmarkUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val events: List<EventCard> = emptyList(),
    val filter: EventFilter = EventFilter(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasNext: Boolean = false,
    val page: Int = 0,
    /** Error of the last refresh; shown full-screen only when there is nothing cached. */
    val error: DomainError? = null,
    /** One-off message for a snackbar (failed join, bookmark...). */
    val message: DomainError? = null
)

class FeedViewModel(
    observeFeed: ObserveFeedUseCase,
    private val getNearbyEvents: GetNearbyEventsUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
    private val joinEvent: JoinEventUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    init {
        // The list always comes from the Room cache; network calls only update it
        viewModelScope.launch {
            observeFeed().collect { events -> _state.update { it.copy(events = events) } }
        }
        refresh()
    }

    fun refresh() {
        if (_state.value.isRefreshing) return
        _state.update { it.copy(isRefreshing = true, error = null) }
        viewModelScope.launch {
            val result = getNearbyEvents(_state.value.filter, page = 0)
            _state.update { state ->
                when (result) {
                    is AppResult.Success -> state.copy(isRefreshing = false, page = 0, hasNext = result.data.hasNext)
                    is AppResult.Failure -> state.copy(isRefreshing = false, error = result.error)
                }
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasNext || current.isLoadingMore || current.isRefreshing) return
        _state.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            val nextPage = current.page + 1
            val result = getNearbyEvents(current.filter, page = nextPage)
            _state.update { state ->
                when (result) {
                    is AppResult.Success -> state.copy(isLoadingMore = false, page = nextPage, hasNext = result.data.hasNext)
                    is AppResult.Failure -> state.copy(isLoadingMore = false, message = result.error)
                }
            }
        }
    }

    fun applyFilter(filter: EventFilter) {
        _state.update { it.copy(filter = filter) }
        refresh()
    }

    fun onBookmark(event: EventCard) {
        viewModelScope.launch {
            val result = toggleBookmark(event.id, event.isBookmarked)
            if (result is AppResult.Failure) _state.update { it.copy(message = result.error) }
        }
    }

    fun onJoin(event: EventCard) {
        viewModelScope.launch {
            val result = joinEvent(event.id)
            if (result is AppResult.Failure) _state.update { it.copy(message = result.error) }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }
}
