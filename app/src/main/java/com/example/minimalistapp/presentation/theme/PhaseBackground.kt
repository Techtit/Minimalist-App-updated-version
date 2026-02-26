package com.example.minimalistapp.presentation.theme

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.minimalistapp.R

/**
 * Full-screen image background that cross-fades between the four
 * time-phase drawables (bg_morning, bg_afternoon, bg_evening, bg_night).
 * A subtle dark overlay is rendered on top for text readability.
 */
@Composable
fun PhaseBackground(
    phase: TimePhase,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Cross-fade between background images
        Crossfade(
            targetState = phase,
            animationSpec = tween(durationMillis = 1000),
            label = "phaseBgCrossfade"
        ) { currentPhase ->
            Image(
                painter = painterResource(id = currentPhase.drawableRes()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle dark scrim for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.15f))
        )

        content()
    }
}

/** Maps each phase to its drawable resource. */
private fun TimePhase.drawableRes(): Int = when (this) {
    TimePhase.Morning   -> R.drawable.bg_morning
    TimePhase.Afternoon -> R.drawable.bg_afternoon
    TimePhase.Evening   -> R.drawable.bg_evening
    TimePhase.Night     -> R.drawable.bg_night
}
