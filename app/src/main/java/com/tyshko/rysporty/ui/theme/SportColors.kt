package com.tyshko.rysporty.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dehaze
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.event.WeatherCondition

val SportType.color: Color
    get() = when (this) {
        SportType.RUNNING, SportType.BASKETBALL -> AccentOrange
        SportType.CYCLING, SportType.VOLLEYBALL -> AccentYellow
        SportType.SWIMMING -> AccentCyan
        SportType.OUTDOOR_FITNESS, SportType.FOOTBALL -> AccentGreen
        SportType.GYM_WORKOUT, SportType.YOGA -> AccentViolet
        SportType.OTHER -> AccentBlue
    }

val SportType.icon: ImageVector
    get() = when (this) {
        SportType.RUNNING -> Icons.AutoMirrored.Filled.DirectionsRun
        SportType.CYCLING -> Icons.Filled.PedalBike
        SportType.SWIMMING -> Icons.Filled.Pool
        SportType.OUTDOOR_FITNESS -> Icons.Filled.SportsGymnastics
        SportType.GYM_WORKOUT -> Icons.Filled.FitnessCenter
        SportType.FOOTBALL -> Icons.Filled.SportsSoccer
        SportType.BASKETBALL -> Icons.Filled.SportsBasketball
        SportType.VOLLEYBALL -> Icons.Filled.SportsVolleyball
        SportType.YOGA -> Icons.Filled.SelfImprovement
        SportType.OTHER -> Icons.Filled.EmojiEvents
    }

val EventStatus.color: Color
    get() = when (this) {
        EventStatus.ACTIVE -> AccentGreen
        EventStatus.FULL -> AccentYellow
        EventStatus.CANCELLED -> ErrorRed
        EventStatus.COMPLETED -> TextSecondary
        EventStatus.UNDER_REVIEW -> AccentViolet
    }

val WeatherCondition.icon: ImageVector
    get() = when (this) {
        WeatherCondition.CLEAR -> Icons.Filled.WbSunny
        WeatherCondition.PARTLY_CLOUDY -> Icons.Filled.WbCloudy
        WeatherCondition.CLOUDY, WeatherCondition.UNKNOWN -> Icons.Filled.Cloud
        WeatherCondition.FOG -> Icons.Filled.Dehaze
        WeatherCondition.DRIZZLE, WeatherCondition.RAIN -> Icons.Filled.Umbrella
        WeatherCondition.SNOW -> Icons.Filled.AcUnit
        WeatherCondition.THUNDERSTORM -> Icons.Filled.FlashOn
    }

val WeatherCondition.color: Color
    get() = when (this) {
        WeatherCondition.CLEAR -> AccentYellow
        WeatherCondition.THUNDERSTORM -> AccentViolet
        WeatherCondition.SNOW, WeatherCondition.RAIN, WeatherCondition.DRIZZLE -> AccentCyan
        else -> TextSecondary
    }
