package com.tyshko.rysporty.feature.event.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.map.DarkMapStyle
import com.tyshko.rysporty.feature.map.markerIcon
import com.tyshko.rysporty.feature.map.toLatLng
import com.tyshko.rysporty.ui.components.ConfirmDialog
import com.tyshko.rysporty.ui.components.ErrorView
import com.tyshko.rysporty.ui.components.LoadingView
import com.tyshko.rysporty.ui.components.PhotoCarousel
import com.tyshko.rysporty.ui.components.Pill
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.components.SportTypePill
import com.tyshko.rysporty.ui.components.StatusPill
import com.tyshko.rysporty.ui.components.TonalButton
import com.tyshko.rysporty.ui.components.UserAvatar
import com.tyshko.rysporty.ui.components.WeatherPill
import com.tyshko.rysporty.ui.theme.AccentBlue
import com.tyshko.rysporty.ui.theme.AccentCyan
import com.tyshko.rysporty.ui.theme.AccentViolet
import com.tyshko.rysporty.ui.theme.AccentYellow
import com.tyshko.rysporty.ui.theme.ErrorRed
import com.tyshko.rysporty.ui.theme.SurfaceCard
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.theme.color
import com.tyshko.rysporty.ui.theme.soft
import com.tyshko.rysporty.ui.util.formatEventDate
import com.tyshko.rysporty.ui.util.formatDuration
import com.tyshko.rysporty.ui.util.formatKm
import com.tyshko.rysporty.ui.util.labelRes
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onComments: (Long) -> Unit,
    onUserClick: (Long) -> Unit,
    viewModel: EventDetailsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }
    var showReport by rememberSaveable { mutableStateOf(false) }
    var showReview by rememberSaveable { mutableStateOf(false) }
    var confirmCancel by rememberSaveable { mutableStateOf(false) }

    val message = state.message?.text() ?: state.info?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.load()
        onPauseOrDispose { }
    }

    val event = state.event

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.event_details_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (event != null) {
                        IconButton(onClick = viewModel::toggleBookmark) {
                            Icon(
                                if (event.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = stringResource(R.string.event_bookmark),
                                tint = AccentViolet
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more))
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            if (event.canEdit()) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.event_edit)) },
                                    onClick = { showMenu = false; onEdit(event.id) }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.event_cancel), color = ErrorRed) },
                                    onClick = { showMenu = false; confirmCancel = true }
                                )
                            }
                            if (event.canReport()) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.event_report)) },
                                    onClick = { showMenu = false; showReport = true }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.event_add_to_calendar)) },
                                onClick = { showMenu = false; viewModel.addToCalendar() }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (event != null) {
                BottomAction(
                    event = event,
                    inProgress = state.isActionInProgress,
                    onJoin = viewModel::join,
                    onLeave = viewModel::leave
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val loadError = state.loadError
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            loadError != null -> ErrorView(loadError, onRetry = viewModel::load, modifier = Modifier.padding(padding))
            event != null -> DetailsContent(
                event = event,
                padding = padding,
                onComments = { onComments(event.id) },
                onUserClick = onUserClick,
                onReview = { showReview = true }
            )
        }
    }

    if (showReport) {
        ReportSheet(
            onSend = { showReport = false; viewModel.report(it) },
            onDismiss = { showReport = false }
        )
    }
    if (showReview) {
        ReviewSheet(
            onSend = { showReview = false; viewModel.review(it) },
            onDismiss = { showReview = false }
        )
    }
    if (confirmCancel) {
        ConfirmDialog(
            title = stringResource(R.string.event_cancel_confirm_title),
            text = stringResource(R.string.event_cancel_confirm_text),
            confirmText = stringResource(R.string.event_cancel),
            destructive = true,
            onConfirm = viewModel::cancel,
            onDismiss = { confirmCancel = false }
        )
    }
}

@Composable
private fun DetailsContent(
    event: EventDetails,
    padding: PaddingValues,
    onComments: () -> Unit,
    onUserClick: (Long) -> Unit,
    onReview: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.fillMaxSize().padding(padding)
    ) {
        item { PhotoCarousel(event.photos) }

        item {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (event.status == EventStatus.UNDER_REVIEW) {
                    Text(stringResource(R.string.event_under_review_hint), color = AccentViolet)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SportTypePill(event.sportType)
                    StatusPill(event.status)
                    Pill(stringResource(event.difficulty.labelRes), AccentBlue)
                    Pill(stringResource(event.environment.labelRes), AccentCyan)
                }
                Text(event.title, style = MaterialTheme.typography.headlineSmall)
            }
        }

        item {
            InfoCard {
                InfoRow(Icons.Filled.CalendarMonth, stringResource(R.string.event_when), event.startTime.formatEventDate())
                InfoRow(Icons.Filled.Timer, stringResource(R.string.event_duration), formatDuration(event.durationMinutes))
                InfoRow(
                    Icons.Filled.Place,
                    stringResource(R.string.event_where),
                    listOfNotNull(event.address, event.distanceKm?.let { stringResource(R.string.event_distance, it.formatKm()) })
                        .joinToString(" · ")
                        .ifBlank { stringResource(R.string.empty_value) }
                )
                InfoRow(
                    Icons.Filled.Cake,
                    stringResource(R.string.event_age),
                    if (event.minAge == null && event.maxAge == null) stringResource(R.string.event_age_any)
                    else stringResource(
                        R.string.event_age_range,
                        event.minAge?.toString() ?: "0",
                        event.maxAge?.toString() ?: "∞"
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        stringResource(R.string.event_weather),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    val weather = event.weather
                    if (weather != null) {
                        WeatherPill(weather)
                    } else {
                        Text(stringResource(R.string.event_weather_unknown), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Column {
                Box(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    val cameraState = rememberCameraPositionState {
                        position = CameraPosition.fromLatLngZoom(event.location.toLatLng(), 15f)
                    }
                    GoogleMap(
                        cameraPositionState = cameraState,
                        properties = MapProperties(mapStyleOptions = DarkMapStyle),
                        uiSettings = MapUiSettings(zoomControlsEnabled = false, scrollGesturesEnabled = false, zoomGesturesEnabled = false),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Marker(
                            state = remember { MarkerState(position = event.location.toLatLng()) },
                            icon = markerIcon(event.sportType.color)
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val uri = Uri.parse(
                            "geo:0,0?q=${event.location.latitude},${event.location.longitude}(${Uri.encode(event.title)})"
                        )
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.event_route), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        item {
            Column {
                Section(stringResource(R.string.event_description))
                Text(event.description, modifier = Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodyLarge)
            }
        }

        item {
            Column {
                Section(stringResource(R.string.event_organizer))
                ListItem(
                    leadingContent = { UserAvatar(event.creator.avatarUrl, event.creator.fullName) },
                    headlineContent = { Text(event.creator.fullName) },
                    supportingContent = { Text("@${event.creator.nickname}") },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onUserClick(event.creator.id) }
                )
            }
        }

        item {
            Column {
                Section(stringResource(R.string.event_participants_title, event.participantsCount))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(event.participants, key = { it.id }) { user ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onUserClick(user.id) }
                        ) {
                            UserAvatar(user.avatarUrl, user.fullName, size = 48.dp)
                            Text(user.firstName, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider()
                ActionRow(Icons.AutoMirrored.Filled.Comment, stringResource(R.string.event_comments, event.commentsCount.toInt()), AccentBlue, onComments)
                if (event.canReview) {
                    ActionRow(Icons.Filled.Star, stringResource(R.string.event_leave_review), AccentYellow, onReview)
                }
            }
        }
    }
}

@Composable
private fun BottomAction(event: EventDetails, inProgress: Boolean, onJoin: () -> Unit, onLeave: () -> Unit) {
    val canJoin = event.canJoin()
    if (!canJoin && !event.canLeave()) return

    Surface(color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.navigationBarsPadding().padding(16.dp)) {
            if (canJoin) {
                PrimaryButton(stringResource(R.string.event_join), onClick = onJoin, isLoading = inProgress)
            } else {
                TonalButton(
                    text = stringResource(R.string.event_leave),
                    color = ErrorRed,
                    onClick = onLeave,
                    enabled = !inProgress,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
    ) {
        Column(Modifier.padding(vertical = 8.dp)) { content() }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        Column(Modifier.padding(start = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ActionRow(icon: ImageVector, text: String, color: Color, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp).background(color.soft(), MaterialTheme.shapes.small)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Text(text, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}
