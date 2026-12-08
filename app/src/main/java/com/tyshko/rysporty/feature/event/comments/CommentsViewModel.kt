package com.tyshko.rysporty.feature.event.comments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.comment.Comment
import com.tyshko.domain.usecase.comment.AddCommentUseCase
import com.tyshko.domain.usecase.comment.DeleteCommentUseCase
import com.tyshko.domain.usecase.comment.GetCommentsUseCase
import com.tyshko.rysporty.navigation.Comments
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommentsUiState(
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val page: Int = 0,
    val hasNext: Boolean = false,
    val input: String = "",
    val isSending: Boolean = false,
    val loadError: DomainError? = null,
    val message: DomainError? = null
)

class CommentsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getComments: GetCommentsUseCase,
    private val addComment: AddCommentUseCase,
    private val deleteComment: DeleteCommentUseCase
) : ViewModel() {

    private val eventId = savedStateHandle.toRoute<Comments>().eventId

    private val _state = MutableStateFlow(CommentsUiState())
    val state: StateFlow<CommentsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = getComments(eventId, page = 0)) {
                is AppResult.Success -> _state.update {
                    it.copy(isLoading = false, comments = result.data.items, page = 0, hasNext = result.data.hasNext)
                }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, loadError = result.error) }
            }
        }
    }

    fun loadMore() {
        val s = _state.value
        if (!s.hasNext || s.isLoadingMore) return
        _state.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            when (val result = getComments(eventId, page = s.page + 1)) {
                is AppResult.Success -> _state.update {
                    it.copy(
                        isLoadingMore = false,
                        comments = (it.comments + result.data.items).distinctBy { c -> c.id },
                        page = s.page + 1,
                        hasNext = result.data.hasNext
                    )
                }
                is AppResult.Failure -> _state.update { it.copy(isLoadingMore = false, message = result.error) }
            }
        }
    }

    fun onInputChange(value: String) = _state.update { it.copy(input = value) }

    fun send() {
        val text = _state.value.input
        if (text.isBlank() || _state.value.isSending) return
        _state.update { it.copy(isSending = true) }
        viewModelScope.launch {
            when (val result = addComment(eventId, text)) {
                is AppResult.Success -> _state.update {
                    it.copy(isSending = false, input = "", comments = listOf(result.data) + it.comments)
                }
                is AppResult.Failure -> _state.update { it.copy(isSending = false, message = result.error) }
            }
        }
    }

    fun delete(comment: Comment) {
        viewModelScope.launch {
            when (val result = deleteComment(eventId, comment.id)) {
                is AppResult.Success -> _state.update { it.copy(comments = it.comments - comment) }
                is AppResult.Failure -> _state.update { it.copy(message = result.error) }
            }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }
}
