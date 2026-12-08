package com.tyshko.rysporty.feature.profile.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.ConfirmDialog
import com.tyshko.rysporty.ui.components.ErrorView
import com.tyshko.rysporty.ui.components.EventCardItem
import com.tyshko.rysporty.ui.components.InfoItem
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.components.RatingStars
import com.tyshko.rysporty.ui.components.TonalButton
import com.tyshko.rysporty.ui.components.UserAvatar
import com.tyshko.rysporty.ui.theme.AccentBlue
import com.tyshko.rysporty.ui.theme.AccentGreen
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.AccentViolet
import com.tyshko.rysporty.ui.theme.AccentYellow
import com.tyshko.rysporty.ui.theme.SurfaceCard
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: (() -> Unit)?,
    onEventClick: (Long) -> Unit,
    onEditProfile: () -> Unit,
    onFriends: () -> Unit,
    onReviews: (Long) -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    var confirmUnfriend by rememberSaveable { mutableStateOf(false) }

    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title)) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                },
                actions = {
                    if (state.isOwnProfile) {
                        IconButton(onClick = onFriends) {
                            Icon(Icons.Filled.Group, contentDescription = stringResource(R.string.profile_friends))
                        }
                        IconButton(onClick = onEditProfile) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.profile_edit))
                        }
                        IconButton(onClick = { confirmLogout = true }) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.profile_logout))
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val profile = state.profile
        val loadError = state.loadError
        when {
            profile == null && state.isLoading -> LoadingView(Modifier.padding(padding))
            profile == null && loadError != null -> ErrorView(loadError, viewModel::load, Modifier.padding(padding))
            profile != null -> {
                val events = if (state.selectedTab == UserEventsType.CREATED) state.createdEvents else state.participatedEvents
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().padding(padding)
                ) {
                    item {
                        ProfileHeader(
                            profile = profile,
                            actionInProgress = state.isActionInProgress,
                            onFriendAction = {
                                if (profile.relation == RelationStatus.FRIENDS) confirmUnfriend = true
                                else viewModel.onFriendAction()
                            },
                            onReviews = { onReviews(profile.id) }
                        )
                    }
                    item {
                        PrimaryTabRow(
                            selectedTabIndex = state.selectedTab.ordinal,
                            containerColor = Color.Transparent
                        ) {
                            Tab(
                                selected = state.selectedTab == UserEventsType.CREATED,
                                onClick = { viewModel.selectTab(UserEventsType.CREATED) },
                                text = { Text(stringResource(R.string.profile_tab_created)) }
                            )
                            Tab(
                                selected = state.selectedTab == UserEventsType.PARTICIPATED,
                                onClick = { viewModel.selectTab(UserEventsType.PARTICIPATED) },
                                text = { Text(stringResource(R.string.profile_tab_participated)) }
                            )
                        }
                    }
                    if (events.isEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.profile_no_events),
                                color = TextSecondary,
                                modifier = Modifier.fillMaxWidth().padding(24.dp)
                            )
                        }
                    }
                    items(events, key = { it.id }) { event ->
                        EventCardItem(
                            event = event,
                            onClick = { onEventClick(event.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = stringResource(R.string.profile_logout_confirm),
            confirmText = stringResource(R.string.profile_logout),
            destructive = true,
            onConfirm = viewModel::logout,
            onDismiss = { confirmLogout = false }
        )
    }
    if (confirmUnfriend) {
        ConfirmDialog(
            title = stringResource(R.string.profile_remove_friend_confirm),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = viewModel::onFriendAction,
            onDismiss = { confirmUnfriend = false }
        )
    }
}

@Composable
private fun ProfileHeader(
    profile: UserProfile,
    actionInProgress: Boolean,
    onFriendAction: () -> Unit,
    onReviews: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        UserAvatar(profile.avatarUrl, profile.fullName, size = 96.dp)
        Text(profile.fullName, style = MaterialTheme.typography.headlineSmall)
        Text(
            "@${profile.nickname} · ${stringResource(R.string.profile_age, profile.age)}",
            color = TextSecondary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            profile.email?.let { InfoItem(Icons.Filled.Email, it) }
            profile.phone?.let { InfoItem(Icons.Filled.Phone, it) }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .background(SurfaceCard, MaterialTheme.shapes.large)
                .padding(vertical = 16.dp)
        ) {
            Stat(profile.createdEventsCount.toString(), stringResource(R.string.profile_created), AccentOrange)
            Stat(profile.participatedEventsCount.toString(), stringResource(R.string.profile_participated), AccentGreen)
            Stat(profile.friendsCount.toString(), stringResource(R.string.profile_friends), AccentBlue)
            Stat(
                profile.averageRating?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                stringResource(R.string.profile_rating),
                AccentYellow
            )
        }

        if (profile.reviewsCount > 0) {
            TextButton(onClick = onReviews) {
                RatingStars(profile.averageRating ?: 0.0)
                Text(stringResource(R.string.profile_reviews, profile.reviewsCount), modifier = Modifier.padding(start = 8.dp))
            }
        }

        if (!profile.isMe) {
            when (profile.relation) {
                RelationStatus.NONE -> PrimaryButton(
                    text = stringResource(R.string.profile_add_friend),
                    onClick = onFriendAction,
                    isLoading = actionInProgress
                )
                RelationStatus.REQUEST_RECEIVED -> PrimaryButton(
                    text = stringResource(R.string.profile_accept_request),
                    onClick = onFriendAction,
                    isLoading = actionInProgress
                )
                RelationStatus.REQUEST_SENT -> TonalButton(
                    text = stringResource(R.string.profile_request_sent),
                    color = AccentViolet,
                    onClick = onFriendAction,
                    enabled = !actionInProgress,
                    modifier = Modifier.fillMaxWidth()
                )
                RelationStatus.FRIENDS -> TonalButton(
                    text = stringResource(R.string.profile_is_friend),
                    color = AccentGreen,
                    onClick = onFriendAction,
                    enabled = !actionInProgress,
                    modifier = Modifier.fillMaxWidth()
                )
                RelationStatus.SELF -> Unit
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}
