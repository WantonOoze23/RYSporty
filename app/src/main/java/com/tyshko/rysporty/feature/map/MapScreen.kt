package com.tyshko.rysporty.feature.map

import android.location.Location
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.theme.AccentCyan
import com.tyshko.rysporty.ui.theme.color
import com.tyshko.rysporty.ui.util.formatShortDateTime
import com.tyshko.rysporty.ui.util.hasLocationPermission
import com.tyshko.rysporty.ui.util.labelRes
import com.tyshko.rysporty.ui.util.rememberLocationPermissionRequest
import com.tyshko.rysporty.ui.util.text
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MapScreen(
    onEventClick: (Long) -> Unit,
    viewModel: MapViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var hasLocation by remember { mutableStateOf(context.hasLocationPermission()) }
    var cameraMovedByUser by remember { mutableStateOf(false) }

    val requestLocation = rememberLocationPermissionRequest { granted ->
        hasLocation = granted
        if (granted) viewModel.locateUser()
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(KyivCenter, 12f)
    }

    LaunchedEffect(state.userLocation) {
        state.userLocation?.let {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(it.toLatLng(), 13f))
            cameraMovedByUser = false
        }
    }
    LaunchedEffect(cameraPositionState.isMoving) {
        if (cameraPositionState.isMoving) cameraMovedByUser = true
    }

    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(mapStyleOptions = DarkMapStyle, isMyLocationEnabled = hasLocation),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
            ) {
                state.points.forEach { point ->
                    key(point.id) {
                        val markerState = remember { MarkerState(position = point.location.toLatLng()) }
                        Marker(
                            state = markerState,
                            title = point.title,
                            snippet = "${context.getString(point.sportType.labelRes)} · ${point.startTime.formatShortDateTime()}",
                            icon = markerIcon(point.sportType.color),
                            onInfoWindowClick = { onEventClick(point.id) }
                        )
                    }
                }
            }

            if (state.isLoading) {
                LinearProgressIndicator(Modifier.align(Alignment.TopCenter).statusBarsPadding())
            }

            AnimatedVisibility(
                visible = cameraMovedByUser && !cameraPositionState.isMoving,
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 16.dp)
            ) {
                ExtendedFloatingActionButton(
                    onClick = {
                        cameraMovedByUser = false
                        val center = cameraPositionState.position.target
                        val bounds = cameraPositionState.projection?.visibleRegion?.latLngBounds
                        val radiusKm = bounds?.let {
                            val result = FloatArray(1)
                            Location.distanceBetween(
                                center.latitude, center.longitude,
                                it.northeast.latitude, it.northeast.longitude,
                                result
                            )
                            (result[0] / 1000.0).coerceIn(1.0, 200.0)
                        } ?: 30.0
                        viewModel.load(center.toGeoPoint(), radiusKm)
                    },
                    icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    text = { Text(stringResource(R.string.map_search_here)) }
                )
            }

            FloatingActionButton(
                onClick = { if (hasLocation) viewModel.locateUser() else requestLocation() },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = AccentCyan,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = stringResource(R.string.map_my_location))
            }
        }
    }
}
