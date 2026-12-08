package com.tyshko.rysporty.ui.theme

import androidx.compose.ui.graphics.Color

val Background = Color(0xFF0F1115)
val Surface = Color(0xFF171A21)
val SurfaceCard = Color(0xFF1F2430)
val SurfaceHigh = Color(0xFF262C3A)
val Outline = Color(0xFF2A303C)
val TextPrimary = Color(0xFFE8EAF0)
val TextSecondary = Color(0xFF9AA3B5)
val TextMuted = Color(0xFF6B7385)

val AccentOrange = Color(0xFFFF8A3D)
val AccentYellow = Color(0xFFFFC93C)
val AccentBlue = Color(0xFF3D8BFF)
val AccentCyan = Color(0xFF3DD6F5)
val AccentGreen = Color(0xFF3DDC84)
val AccentViolet = Color(0xFFA66CFF)
val ErrorRed = Color(0xFFFF5C6C)

/** Dark text for filled accent buttons. */
val OnAccent = Color(0xFF1A0E05)

/** Translucent version of an accent for chip / badge backgrounds. */
fun Color.soft(): Color = copy(alpha = 0.16f)

fun Color.outlineSoft(): Color = copy(alpha = 0.32f)
