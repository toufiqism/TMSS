package com.banglatrac.tmss.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.banglatrac.tmss.R
import com.banglatrac.tmss.ui.theme.TmsPageBackground

/**
 * Dedicated splash: the brand logo centered on the page background, rotating a continuous 360°.
 * Background matches the window/system-splash color (@color/tms_page_background) so the hand-off
 * from the OS launch frame into this Compose screen is seamless.
 *
 * The rotation is an infinite transition — how long the splash actually stays on screen is decided
 * by the caller (TmssApp gates on a minimum display time AND session resolution).
 */
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            // 1000ms per full turn → ~2 full rotations across the 2s minimum hold.
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "logoRotation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TmsPageBackground),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bg_splash_logo),
            contentDescription = null,
            modifier = Modifier
                .size(116.dp)
                .rotate(rotation)
        )
    }
}
