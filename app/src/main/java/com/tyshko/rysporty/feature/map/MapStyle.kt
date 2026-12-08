package com.tyshko.rysporty.feature.map

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.tyshko.domain.model.common.GeoPoint

/** Dark Google Maps style matching the app palette. */
val DarkMapStyle = MapStyleOptions(
    """
    [
      {"elementType":"geometry","stylers":[{"color":"#171a21"}]},
      {"elementType":"labels.text.fill","stylers":[{"color":"#9aa3b5"}]},
      {"elementType":"labels.text.stroke","stylers":[{"color":"#0f1115"}]},
      {"featureType":"administrative","elementType":"geometry","stylers":[{"color":"#2a303c"}]},
      {"featureType":"poi","elementType":"geometry","stylers":[{"color":"#1f2430"}]},
      {"featureType":"poi.park","elementType":"geometry","stylers":[{"color":"#16261f"}]},
      {"featureType":"road","elementType":"geometry","stylers":[{"color":"#262c3a"}]},
      {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#1f2430"}]},
      {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#2f3647"}]},
      {"featureType":"transit","elementType":"geometry","stylers":[{"color":"#1f2430"}]},
      {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0b1a2a"}]},
      {"featureType":"water","elementType":"labels.text.fill","stylers":[{"color":"#3d8bff"}]}
    ]
    """.trimIndent()
)

val KyivCenter = LatLng(50.4501, 30.5234)

fun GeoPoint.toLatLng() = LatLng(latitude, longitude)

fun LatLng.toGeoPoint() = GeoPoint(latitude, longitude)

/** Default marker tinted with the accent color of the sport type. */
fun markerIcon(color: Color): BitmapDescriptor {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    return BitmapDescriptorFactory.defaultMarker(hsv[0])
}
