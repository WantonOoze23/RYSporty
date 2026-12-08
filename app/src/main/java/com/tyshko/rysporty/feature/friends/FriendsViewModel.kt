package com.tyshko.rysporty.feature.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.friend.FriendRequests
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.usecase.friend.GetFriendRequestsUseCase
import com.tyshko.domain.usecase.friend.GetFriendsUseCase
import com.tyshko.domain.usecase.friend.RemoveFriendUseCase
import com.tyshko.domain.usecase.friend.RespondToFriendRequestUseCase
import com.tyshko.domain.usecase.friend.SendFriendRequestUseCase
import com.tyshko.domain.usecase.user.SearchUsersUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FriendsTab { FRIENDS, REQUESTS, SEARCH }

data class FriendsUiState(
    val tab: FriendsTab = FriendsTab.FRIENDS,
    val friends: List<UserShort> = emptyList(),
    val requests: FriendRequests = FriendRequests(emptyList(), emptyList()),
    val query: String = "",
    val searchResults: List<UserShort> = emptyList(),
    /** Relations changed on this screen, so search results show the right button. */
    val relations: Map<Long, RelationStatus> = emptyMap(),
    val isLoading: Boolean = true,
    val message: DomainError? = null
)

@OptIn(FlowPreview::class)
class FriendsViewModel(
    private val getFriends: GetFriendsUseCase,
    private val getFriendRequests: GetFriendRequestsUseCase,
    private val searchUsers: SearchUsersUseCase,
    private val sendFriendRequest: SendFriendRequestUseCase,
    private val respondToFriendRequest: RespondToFriendRequestUseCase,
    private val removeFriend: RemoveFriendUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(FriendsUiState())
    val state: StateFlow<FriendsUiState> = _state.asStateFlow()

    init {
        refresh()
        viewModelScope.launch {
            _state.map { it.query.trim() }
                .distinctUntilChanged()
                .debounce(SEARCH_DEBOUNCE_MS)
                .collect { query ->
                    val result = searchUsers(query)
                    _state.update {
                        when (result) {
                            is AppResult.Success -> it.copy(searchResults = result.data)
                            is AppResult.Failure -> it.copy(message = result.error)
                        }
                    }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val friends = getFriends()
            val requests = getFriendRequests()
            _state.update {
                it.copy(
                    isLoading = false,
                    friends = (friends as? AppResult.Success)?.data ?: it.friends,
                    requests = (requests as? AppResult.Success)?.data ?: it.requests,
                    message = (friends as? AppResult.Failure)?.error ?: (requests as? AppResult.Failure)?.error
                )
            }
        }
    }

    fun selectTab(tab: FriendsTab) = _state.update { it.copy(tab = tab) }

    fun onQueryChange(query: String) = _state.update { it.copy(query = query) }

    fun relationOf(user: UserShort): RelationStatus {
        val s = _state.value
        s.relations[user.id]?.let { return it }
        return when {
            s.friends.any { it.id == user.id } -> RelationStatus.FRIENDS
            s.requests.outgoing.any { it.user.id == user.id } -> RelationStatus.REQUEST_SENT
            s.requests.incoming.any { it.user.id == user.id } -> RelationStatus.REQUEST_RECEIVED
            else -> RelationStatus.NONE
        }
    }

    fun sendRequest(user: UserShort) = runAction { sendFriendRequest(user.id) }

    fun accept(requestId: Long) = runAction { respondToFriendRequest(requestId, accept = true) }

    fun decline(requestId: Long) = runAction { respondToFriendRequest(requestId, accept = false) }

    /** Unfriend or cancel an outgoing request. */
    fun remove(user: UserShort) = runAction { removeFriend(user.id) }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    private fun runAction(action: suspend () -> AppResult<com.tyshko.domain.model.friend.FriendshipState>) {
        viewModelScope.launch {
            when (val result = action()) {
                is AppResult.Success -> {
                    _state.update { it.copy(relations = it.relations + (result.data.userId to result.data.relation)) }
                    refresh()
                }
                is AppResult.Failure -> _state.update { it.copy(message = result.error) }
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
