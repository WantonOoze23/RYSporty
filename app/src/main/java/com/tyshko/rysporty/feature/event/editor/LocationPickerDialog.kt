package com.tyshko.rysporty.feature.event.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.map.DarkMapStyle
import com.tyshko.rysporty.feature.map.KyivCenter
import com.tyshko.rysporty.feature.map.toGeoPoint
import com.tyshko.rysporty.feature.map.toLatLng
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.SurfaceCard

/** Full-screen map: the user moves the map under a fixed pin in the center. */
@Composable
fun LocationPickerDialog(
    initial: GeoPoint?,
    onPicked: (GeoPoint) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val cameraState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(initial?.toLatLng() ?: KyivCenter, 15f)
        }

        Box(Modifier.fillMaxSize()) {
            GoogleMap(
                cameraPositionState = cameraState,
                properties = MapProperties(mapStyleOptions = DarkMapStyle),
                uiSettings = MapUiSettings(zoomControlsEnabled = false),
                modifier = Modifier.fillMaxSize()
            )

            Icon(
                Icons.Filled.Place,
                contentDescription = null,
                tint = AccentOrange,
                // Lift the pin so its tip, not its center, points at the map center
                modifier = Modifier.align(Alignment.Center).size(48.dp).offset(y = (-24).dp)
            )

            FilledIconButton(
                onClick = onDismiss,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceCard),
                modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_cancel))
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.editor_pick_location_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    PrimaryButton(
                        text = stringResource(R.string.editor_use_point),
                        onClick = { onPicked(cameraState.position.target.toGeoPoint()) }
                    )
                }
            }
        }
    }
}
