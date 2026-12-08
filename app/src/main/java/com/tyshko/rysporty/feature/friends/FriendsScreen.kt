package com.tyshko.rysporty.feature.friends

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.user.UserShort
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.EmptyView
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.TonalButton
import com.tyshko.rysporty.ui.components.UserAvatar
import com.tyshko.rysporty.ui.theme.AccentBlue
import com.tyshko.rysporty.ui.theme.AccentGreen
import com.tyshko.rysporty.ui.theme.AccentViolet
import com.tyshko.rysporty.ui.theme.ErrorRed
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    onBack: () -> Unit,
    onUserClick: (Long) -> Unit,
    viewModel: FriendsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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
                title = { Text(stringResource(R.string.friends_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = state.tab.ordinal, containerColor = Color.Transparent) {
                Tab(
                    selected = state.tab == FriendsTab.FRIENDS,
                    onClick = { viewModel.selectTab(FriendsTab.FRIENDS) },
                    text = { Text(stringResource(R.string.friends_tab_friends)) }
                )
                Tab(
                    selected = state.tab == FriendsTab.REQUESTS,
                    onClick = { viewModel.selectTab(FriendsTab.REQUESTS) },
                    text = {
                        BadgedBox(badge = { if (state.requests.incoming.isNotEmpty()) Badge { Text("${state.requests.incoming.size}") } }) {
                            Text(stringResource(R.string.friends_tab_requests))
                        }
                    }
                )
                Tab(
                    selected = state.tab == FriendsTab.SEARCH,
                    onClick = { viewModel.selectTab(FriendsTab.SEARCH) },
                    text = { Text(stringResource(R.string.friends_tab_search)) }
                )
            }

            when {
                state.isLoading -> LoadingView()
                state.tab == FriendsTab.FRIENDS -> FriendsList(state.friends, onUserClick)
                state.tab == FriendsTab.REQUESTS -> RequestsList(state, viewModel, onUserClick)
                else -> SearchList(state, viewModel, onUserClick)
            }
        }
    }
}

@Composable
private fun FriendsList(friends: List<UserShort>, onUserClick: (Long) -> Unit) {
    if (friends.isEmpty()) {
        EmptyView(Icons.Filled.Group, stringResource(R.string.friends_empty), null)
        return
    }
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(friends, key = { it.id }) { user -> UserRow(user, onClick = { onUserClick(user.id) }) }
    }
}

@Composable
private fun RequestsList(state: FriendsUiState, viewModel: FriendsViewModel, onUserClick: (Long) -> Unit) {
    val requests = state.requests
    if (requests.incoming.isEmpty() && requests.outgoing.isEmpty()) {
        EmptyView(Icons.Filled.Group, stringResource(R.string.friends_requests_empty), null)
        return
    }
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        if (requests.incoming.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.friends_incoming)) }
            items(requests.incoming, key = { "in${it.id}" }) { request ->
                UserRow(request.user, onClick = { onUserClick(request.user.id) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TonalButton(stringResource(R.string.friends_accept), AccentGreen, { viewModel.accept(request.id) })
                        TonalButton(stringResource(R.string.friends_decline), ErrorRed, { viewModel.decline(request.id) })
                    }
                }
            }
        }
        if (requests.outgoing.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.friends_outgoing)) }
            items(requests.outgoing, key = { "out${it.id}" }) { request ->
                UserRow(request.user, onClick = { onUserClick(request.user.id) }) {
                    TonalButton(stringResource(R.string.friends_cancel_request), AccentViolet, { viewModel.remove(request.user) })
                }
            }
        }
    }
}

@Composable
private fun SearchList(state: FriendsUiState, viewModel: FriendsViewModel, onUserClick: (Long) -> Unit) {
    Column {
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = { Text(stringResource(R.string.friends_search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        )
        if (state.query.trim().length >= 2 && state.searchResults.isEmpty()) {
            EmptyView(Icons.Filled.PersonSearch, stringResource(R.string.friends_search_empty), null)
        } else {
            LazyColumn {
                items(state.searchResults, key = { it.id }) { user ->
                    UserRow(user, onClick = { onUserClick(user.id) }) {
                        when (viewModel.relationOf(user)) {
                            RelationStatus.NONE ->
                                TonalButton(stringResource(R.string.friends_add), AccentBlue, { viewModel.sendRequest(user) })
                            RelationStatus.REQUEST_SENT ->
                                TonalButton(stringResource(R.string.profile_request_sent), AccentViolet, { viewModel.remove(user) })
                            RelationStatus.REQUEST_RECEIVED ->
                                TonalButton(stringResource(R.string.friends_accept), AccentGreen, { viewModel.sendRequest(user) })
                            RelationStatus.FRIENDS, RelationStatus.SELF ->
                                Text(stringResource(R.string.profile_is_friend), color = AccentGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRow(user: UserShort, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    ListItem(
        leadingContent = { UserAvatar(user.avatarUrl, user.fullName) },
        headlineContent = { Text(user.fullName) },
        supportingContent = { Text("@${user.nickname}", color = TextSecondary) },
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
