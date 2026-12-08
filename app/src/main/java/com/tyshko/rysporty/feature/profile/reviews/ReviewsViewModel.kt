package com.tyshko.rysporty.feature.profile.reviews

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.review.OrganizerReviews
import com.tyshko.domain.usecase.review.GetOrganizerReviewsUseCase
import com.tyshko.rysporty.navigation.Reviews
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewsUiState(
    val reviews: OrganizerReviews? = null,
    val isLoading: Boolean = true,
    val error: DomainError? = null
)

class ReviewsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getOrganizerReviews: GetOrganizerReviewsUseCase
) : ViewModel() {

    private val userId = savedStateHandle.toRoute<Reviews>().userId

    private val _state = MutableStateFlow(ReviewsUiState())
    val state: StateFlow<ReviewsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = getOrganizerReviews(userId)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, reviews = result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
