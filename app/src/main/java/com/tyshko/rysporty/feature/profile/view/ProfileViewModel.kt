package com.tyshko.rysporty.feature.profile.view

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.usecase.auth.LogoutUseCase
import com.tyshko.domain.usecase.friend.RemoveFriendUseCase
import com.tyshko.domain.usecase.friend.RespondToFriendRequestUseCase
import com.tyshko.domain.usecase.friend.SendFriendRequestUseCase
import com.tyshko.domain.usecase.user.GetMyProfileUseCase
import com.tyshko.domain.usecase.user.GetUserEventsUseCase
import com.tyshko.domain.usecase.user.GetUserProfileUseCase
import com.tyshko.domain.usecase.user.ObserveMyProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isOwnProfile: Boolean = true,
    val profile: UserProfile? = null,
    val createdEvents: List<EventCard> = emptyList(),
    val participatedEvents: List<EventCard> = emptyList(),
    val selectedTab: UserEventsType = UserEventsType.CREATED,
    val isLoading: Boolean = true,
    val isActionInProgress: Boolean = false,
    val loadError: DomainError? = null,
    val message: DomainError? = null
)

/** Serves both the own profile tab (no userId) and other users' profiles. */
class ProfileViewModel(
    savedStateHandle: SavedStateHandle,
    private val observeMyProfile: ObserveMyProfileUseCase,
    private val getMyProfile: GetMyProfileUseCase,
    private val getUserProfile: GetUserProfileUseCase,
    private val getUserEvents: GetUserEventsUseCase,
    private val sendFriendRequest: SendFriendRequestUseCase,
    private val respondToFriendRequest: RespondToFriendRequestUseCase,
    private val removeFriend: RemoveFriendUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val userId: Long? = savedStateHandle.get<Long>("userId")

    private val _state = MutableStateFlow(ProfileUiState(isOwnProfile = userId == null))
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        if (userId == null) {
            viewModelScope.launch {
                observeMyProfile().filterNotNull().collect { profile ->
                    _state.update { it.copy(profile = profile, isLoading = false) }
                }
            }
        }
        load()
    }

    fun load() {
        _state.update { it.copy(isLoading = it.profile == null, loadError = null) }
        viewModelScope.launch {
            val result = if (userId == null) getMyProfile() else getUserProfile(userId)
            when (result) {
                is AppResult.Success -> {
                    _state.update { it.copy(profile = result.data, isLoading = false) }
                    loadEvents(result.data.id)
                }
                is AppResult.Failure -> _state.update {
                    if (it.profile == null) it.copy(isLoading = false, loadError = result.error)
                    else it.copy(isLoading = false, message = result.error)
                }
            }
        }
    }

    private suspend fun loadEvents(profileId: Long) {
        val created = getUserEvents(profileId, UserEventsType.CREATED)
        val participated = getUserEvents(profileId, UserEventsType.PARTICIPATED)
        _state.update {
            it.copy(
                createdEvents = (created as? AppResult.Success)?.data ?: it.createdEvents,
                participatedEvents = (participated as? AppResult.Success)?.data ?: it.participatedEvents
            )
        }
    }

    fun selectTab(tab: UserEventsType) = _state.update { it.copy(selectedTab = tab) }

    /** One button whose action depends on the current relation. */
    fun onFriendAction() {
        val profile = _state.value.profile ?: return
        if (_state.value.isActionInProgress) return
        _state.update { it.copy(isActionInProgress = true) }
        viewModelScope.launch {
            val result = when (profile.relation) {
                RelationStatus.NONE -> sendFriendRequest(profile.id)
                RelationStatus.REQUEST_RECEIVED -> {
                    val requestId = profile.friendshipId
                    if (requestId != null) respondToFriendRequest(requestId, accept = true) else sendFriendRequest(profile.id)
                }
                RelationStatus.REQUEST_SENT, RelationStatus.FRIENDS -> removeFriend(profile.id)
                RelationStatus.SELF -> null
            }
            _state.update { state ->
                when (result) {
                    is AppResult.Success -> state.copy(
                        isActionInProgress = false,
                        profile = state.profile?.copy(
                            relation = result.data.relation,
                            friendshipId = result.data.friendshipId
                        )
                    )
                    is AppResult.Failure -> state.copy(isActionInProgress = false, message = result.error)
                    null -> state.copy(isActionInProgress = false)
                }
            }
        }
    }

    fun logout() {
        // Navigation to the landing screen happens when the session flow emits null
        viewModelScope.launch { logoutUseCase() }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }
}
