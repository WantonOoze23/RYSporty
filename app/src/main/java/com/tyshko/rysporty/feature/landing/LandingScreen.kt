package com.tyshko.rysporty.feature.landing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.components.PrimaryButton
import com.tyshko.rysporty.ui.components.SecondaryButton
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.Background
import com.tyshko.rysporty.ui.theme.OnAccent
import com.tyshko.rysporty.ui.theme.TextPrimary
import com.tyshko.rysporty.ui.theme.TextSecondary
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LandingScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onLoggedIn: () -> Unit,
    viewModel: LandingViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        if (state == LandingState.GO_TO_MAIN) onLoggedIn()
    }

    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(700))
    }
    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    Box(Modifier.fillMaxSize().background(Background)) {
        BubblesBackground(Modifier.fillMaxSize())

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                    alpha = logoAlpha.value
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(88.dp)
                    .background(AccentOrange, RoundedCornerShape(28.dp))
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.DirectionsRun,
                    contentDescription = null,
                    tint = OnAccent,
                    modifier = Modifier.size(52.dp)
                )
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AccentOrange)) { append("RY") }
                    withStyle(SpanStyle(color = TextPrimary)) { append("Sporty") }
                },
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                stringResource(R.string.landing_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }

        AnimatedVisibility(
            visible = state == LandingState.SHOW_ACTIONS,
            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(text = stringResource(R.string.landing_login), onClick = onLogin)
                SecondaryButton(text = stringResource(R.string.landing_register), onClick = onRegister)
            }
        }
    }
}
