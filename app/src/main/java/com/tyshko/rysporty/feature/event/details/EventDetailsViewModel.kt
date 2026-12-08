package com.tyshko.rysporty.feature.event.details

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.review.ReviewDraft
import com.tyshko.domain.usecase.event.AddEventToCalendarUseCase
import com.tyshko.domain.usecase.event.CancelEventUseCase
import com.tyshko.domain.usecase.event.GetEventDetailsUseCase
import com.tyshko.domain.usecase.event.JoinEventUseCase
import com.tyshko.domain.usecase.event.LeaveEventUseCase
import com.tyshko.domain.usecase.event.ReportEventUseCase
import com.tyshko.domain.usecase.event.ToggleBookmarkUseCase
import com.tyshko.domain.usecase.review.LeaveReviewUseCase
import com.tyshko.rysporty.R
import com.tyshko.rysporty.navigation.EventDetails as EventDetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventDetailsUiState(
    val event: EventDetails? = null,
    val isLoading: Boolean = true,
    val isActionInProgress: Boolean = false,
    val loadError: DomainError? = null,
    val message: DomainError? = null,
    @StringRes val info: Int? = null
)

class EventDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getEventDetails: GetEventDetailsUseCase,
    private val joinEvent: JoinEventUseCase,
    private val leaveEvent: LeaveEventUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val cancelEvent: CancelEventUseCase,
    private val reportEvent: ReportEventUseCase,
    private val leaveReview: LeaveReviewUseCase,
    private val addToCalendarUseCase: AddEventToCalendarUseCase
) : ViewModel() {

    private val eventId = savedStateHandle.toRoute<EventDetailsRoute>().eventId

    private val _state = MutableStateFlow(EventDetailsUiState())
    val state: StateFlow<EventDetailsUiState> = _state.asStateFlow()

    /** Called on every resume, so changes made in the editor show up on return. */
    fun load() {
        _state.update { it.copy(isLoading = it.event == null, loadError = null) }
        viewModelScope.launch {
            when (val result = getEventDetails(eventId)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, event = result.data) }
                is AppResult.Failure -> _state.update {
                    if (it.event == null) it.copy(isLoading = false, loadError = result.error)
                    else it.copy(isLoading = false, message = result.error)
                }
            }
        }
    }

    fun join() = runAction(reloadAfter = true) { joinEvent(eventId) }

    fun leave() = runAction(reloadAfter = true) { leaveEvent(eventId) }

    fun cancel() = runAction(reloadAfter = true) { cancelEvent(eventId) }

    fun toggleBookmark() {
        val event = _state.value.event ?: return
        runAction(reloadAfter = false) {
            toggleBookmarkUseCase(eventId, event.isBookmarked).also { result ->
                if (result is AppResult.Success) {
                    _state.update { it.copy(event = it.event?.copy(isBookmarked = result.data)) }
                }
            }
        }
    }

    fun report(report: EventReport) = runAction(reloadAfter = false, successInfo = R.string.event_report_sent) {
        reportEvent(eventId, report)
    }

    fun review(draft: ReviewDraft) = runAction(reloadAfter = true, successInfo = R.string.event_review_sent) {
        leaveReview(eventId, draft)
    }

    fun addToCalendar() {
        val event = _state.value.event ?: return
        viewModelScope.launch {
            val result = addToCalendarUseCase(event)
            if (result is AppResult.Failure) {
                _state.update { it.copy(info = R.string.error_calendar) }
            }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null, info = null) }

    private fun runAction(
        reloadAfter: Boolean,
        @StringRes successInfo: Int? = null,
        action: suspend () -> AppResult<*>
    ) {
        if (_state.value.isActionInProgress) return
        _state.update { it.copy(isActionInProgress = true) }
        viewModelScope.launch {
            val result = action()
            _state.update {
                when (result) {
                    is AppResult.Success -> it.copy(isActionInProgress = false, info = successInfo)
                    is AppResult.Failure -> it.copy(isActionInProgress = false, message = result.error)
                }
            }
            if (reloadAfter && result is AppResult.Success) load()
        }
    }
}
