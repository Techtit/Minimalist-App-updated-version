package com.example.minimalistapp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf

/**
 * CompositionLocal that exposes the current [TimePhase] so every
 * composable in the tree can read it without parameter drilling.
 */
val LocalPhase = compositionLocalOf<TimePhase> { TimePhase.Morning }

// ── Colour schemes matched to background images ────────────────────

private val MorningScheme = lightColorScheme(
    primary       = MorningPrimary,
    secondary     = MorningSecondary,
    tertiary      = MorningTertiary,
    background    = MorningBackground,
    surface       = MorningSurface,
    onPrimary     = MorningOnPrimary,
    onBackground  = MorningOnBg,
    onSurface     = MorningOnBg,
    surfaceVariant = MorningSurface,
    onSurfaceVariant = MorningOnBg
)

private val AfternoonScheme = lightColorScheme(
    primary       = AfternoonPrimary,
    secondary     = AfternoonSecondary,
    tertiary      = AfternoonTertiary,
    background    = AfternoonBackground,
    surface       = AfternoonSurface,
    onPrimary     = AfternoonOnPrimary,
    onBackground  = AfternoonOnBg,
    onSurface     = AfternoonOnBg,
    surfaceVariant = AfternoonSurface,
    onSurfaceVariant = AfternoonOnBg
)

// Evening image is lavender-based but with a vivid purple cloud,
// using lightColorScheme since the bottom half is pale lavender.
private val EveningScheme = lightColorScheme(
    primary       = EveningPrimary,
    secondary     = EveningSecondary,
    tertiary      = EveningTertiary,
    background    = EveningBackground,
    surface       = EveningSurface,
    onPrimary     = EveningOnPrimary,
    onBackground  = EveningOnBg,
    onSurface     = EveningOnBg,
    surfaceVariant = EveningSurface,
    onSurfaceVariant = EveningOnBg
)

// Night image is near-black with a violet aurora — full dark scheme.
private val NightScheme = darkColorScheme(
    primary       = NightPrimary,
    secondary     = NightSecondary,
    tertiary      = NightTertiary,
    background    = NightBackground,
    surface       = NightSurface,
    onPrimary     = NightOnPrimary,
    onBackground  = NightOnBg,
    onSurface     = NightOnBg,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightOnBg
)

// ── Theme entry point ───────────────────────────────────────────────

@Composable
fun MinimalistAppTheme(
    phase: TimePhase = LocalPhase.current,
    content: @Composable () -> Unit
) {
    val colorScheme = when (phase) {
        TimePhase.Morning   -> MorningScheme
        TimePhase.Afternoon -> AfternoonScheme
        TimePhase.Evening   -> EveningScheme
        TimePhase.Night     -> NightScheme
    }

    CompositionLocalProvider(LocalPhase provides phase) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = Typography,
            content     = content
        )
    }
}