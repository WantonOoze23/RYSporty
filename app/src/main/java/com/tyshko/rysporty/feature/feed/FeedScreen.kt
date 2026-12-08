package com.tyshko.rysporty.feature.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.EmptyView
import com.tyshko.rysporty.ui.components.ErrorView
import com.tyshko.rysporty.ui.components.EventCardItem
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.theme.AccentCyan
import com.tyshko.rysporty.ui.theme.soft
import com.tyshko.rysporty.ui.util.hasLocationPermission
import com.tyshko.rysporty.ui.util.rememberLocationPermissionRequest
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onEventClick: (Long) -> Unit,
    viewModel: FeedViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var hasLocation by remember { mutableStateOf(context.hasLocationPermission()) }

    val requestLocation = rememberLocationPermissionRequest { granted ->
        hasLocation = granted
        if (granted) viewModel.refresh()
    }
    LaunchedEffect(Unit) {
        if (!hasLocation) requestLocation()
    }

    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) viewModel.loadMore()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feed_title)) },
                actions = {
                    IconButton(onClick = { showFilters = true }) {
                        BadgedBox(badge = { if (state.filter.hasActiveFilters) Badge() }) {
                            Icon(Icons.Filled.Tune, contentDescription = stringResource(R.string.feed_filters))
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing && state.events.isNotEmpty(),
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            val error = state.error
            when {
                state.events.isEmpty() && state.isRefreshing -> LoadingView()
                state.events.isEmpty() && error != null -> ErrorView(error, onRetry = viewModel::refresh)
                state.events.isEmpty() -> EmptyView(
                    icon = Icons.Filled.EventBusy,
                    title = stringResource(R.string.feed_empty_title),
                    subtitle = stringResource(R.string.feed_empty_subtitle)
                )
                else -> LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (!hasLocation) {
                        item { LocationHint(onAllow = requestLocation) }
                    }
                    items(state.events, key = { it.id }) { event ->
                        EventCardItem(
                            event = event,
                            onClick = { onEventClick(event.id) },
                            onJoin = { viewModel.onJoin(event) },
                            onBookmark = { viewModel.onBookmark(event) }
                        )
                    }
                    if (state.isLoadingMore) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilters) {
        FilterSheet(
            initial = state.filter,
            onApply = {
                showFilters = false
                viewModel.applyFilter(it)
            },
            onDismiss = { showFilters = false }
        )
    }
}

@Composable
private fun LocationHint(onAllow: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = AccentCyan.soft())) {
        ListItem(
            leadingContent = { Icon(Icons.Filled.MyLocation, contentDescription = null, tint = AccentCyan) },
            headlineContent = { Text(stringResource(R.string.feed_location_hint)) },
            trailingContent = {
                TextButton(onClick = onAllow) { Text(stringResource(R.string.feed_allow_location), color = AccentCyan) }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}
