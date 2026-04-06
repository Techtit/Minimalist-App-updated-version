package com.example.minimalistapp.presentation.wellness

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.example.minimalistapp.data.local.FeedInsightEntity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.minimalistapp.presentation.theme.LocalPhase
import com.example.minimalistapp.presentation.theme.TimePhase

// ── Glass card colours ──────────────────────────────────────────────
private val GlassBg = Color.White.copy(alpha = 0.15f)
private val GlassAccent = Color.White.copy(alpha = 0.70f)
private val GlassSubtle = Color.White.copy(alpha = 0.50f)

@Composable
fun WellnessScreen(
    modifier: Modifier = Modifier,
    onSleepCardClick: () -> Unit = {},
    viewModel: WellnessViewModel = hiltViewModel()
) {
    val sleep by viewModel.sleepSession.collectAsState()
    val phase = LocalPhase.current
    var showDietSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = 24.dp, bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Header ──────────────────────────────────────────────────
        item {
            Text(
                text = "Wellness",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tools for your mental and physical wellbeing",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
            )
        }

        // ── Digital Diet Insights Card ──────────────────────────────
        item {
            val insight by viewModel.latestInsight.collectAsState()
            DigitalDietCard(
                insight = insight,
                onClick = { if (insight != null) showDietSheet = true }
            )
        }

        // ── Sleep Analysis Card ─────────────────────────────────────
        item {
            SleepAnalysisCard(
                efficiencyPct = sleep?.let { estimateEfficiency(it.durationMillis) } ?: 0,
                deepSleepPct  = sleep?.let { estimateDeep(it.durationMillis) } ?: 0,
                remSleepPct   = sleep?.let { estimateRem(it.durationMillis) } ?: 0,
                onClick = onSleepCardClick
            )
        }

        // ── Meditation + Breathing  (side by side) ──────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MeditationCard(
                    phase = phase,
                    modifier = Modifier.weight(1f)
                )
                BreathingCard(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── Focus Timer + Water Tracker  (side by side) ─────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FocusTimerCard(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
                WaterTrackerCard(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Modal Bottom Sheet
    val insight by viewModel.latestInsight.collectAsState()
    if (showDietSheet && insight != null) {
        DigitalDietDetailSheet(
            insight = insight!!,
            onDismiss = { showDietSheet = false }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Sleep Analysis Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun SleepAnalysisCard(
    efficiencyPct: Int,
    deepSleepPct: Int,
    remSleepPct: Int,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassBg)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column {
            // Title row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Nightlight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sleep Analysis",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = GlassSubtle,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Three stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SleepStat(value = "$efficiencyPct%", label = "Efficiency")
                SleepStat(value = "$deepSleepPct%", label = "Deep Sleep")
                SleepStat(value = "$remSleepPct%", label = "REM Sleep")
            }
        }
    }
}

@Composable
private fun SleepStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GlassAccent
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Meditation Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun MeditationCard(phase: TimePhase, modifier: Modifier = Modifier) {
    val title = when (phase) {
        TimePhase.Morning   -> "Morning\nMeditation"
        TimePhase.Afternoon -> "Afternoon\nMeditation"
        TimePhase.Evening   -> "Evening\nMeditation"
        TimePhase.Night     -> "Night\nMeditation"
    }
    val subtitle = when (phase) {
        TimePhase.Morning   -> "Energize your day"
        TimePhase.Afternoon -> "Reset and recharge\nyour mind"
        TimePhase.Evening   -> "Unwind and\nrelax gently"
        TimePhase.Night     -> "Calm your mind\nfor sleep"
    }

    Box(
        modifier = modifier
            .height(240.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassBg)
            .clickable { /* TODO: launch meditation */ }
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassSubtle
                )
            }

            Column {
                // Play button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play Meditation",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Progress bar
                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = GlassBg,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "5 minutes",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Breathing Exercise Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun BreathingCard(
    viewModel: WellnessViewModel,
    modifier: Modifier = Modifier
) {
    val active by viewModel.breathingActive.collectAsState()
    val phase by viewModel.breathingPhase.collectAsState()
    val progress by viewModel.breathingProgress.collectAsState()

    // Gentle pulsing scale when active
    val infiniteTransition = rememberInfiniteTransition(label = "breathPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .height(240.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassBg)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Breathing\nExercise",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Take a moment to\nbreathe and center\nyourself",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassSubtle
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (active) {
                    Text(
                        text = phase,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .scale(pulseScale)
                            .animateContentSize()
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = GlassBg,
                    )
                    Spacer(Modifier.height(10.dp))
                }

                // Start / Stop button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                        .clickable { viewModel.toggleBreathing() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (active) "Stop" else "Start\nBreathing",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Focus Timer Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun FocusTimerCard(
    viewModel: WellnessViewModel,
    modifier: Modifier = Modifier
) {
    val seconds by viewModel.focusSecondsRemaining.collectAsState()
    val running by viewModel.focusRunning.collectAsState()
    val progress = viewModel.focusProgress

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300),
        label = "focusProgress"
    )

    val mm = seconds / 60
    val ss = seconds % 60
    val timeText = "%02d:%02d".format(mm, ss)

    Box(
        modifier = modifier
            .height(260.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassBg)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Focus Timer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Ready to focus?",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassSubtle
                )
            }

            // Timer display
            Text(
                text = timeText,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Column {
                // Progress bar
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = GlassBg,
                )

                Spacer(Modifier.height(12.dp))

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Start / Pause
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                            .clickable { viewModel.toggleFocus() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (running) "Pause" else "Start",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    // Reset
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassBg)
                            .clickable { viewModel.resetFocus() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Reset",
                            tint = GlassAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Water Tracker Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WaterTrackerCard(
    viewModel: WellnessViewModel,
    modifier: Modifier = Modifier
) {
    val glasses by viewModel.waterGlasses.collectAsState()
    val goal = viewModel.waterGoal
    val fillFraction by animateFloatAsState(
        targetValue = glasses / goal.toFloat(),
        animationSpec = tween(400),
        label = "waterFill"
    )

    Box(
        modifier = modifier
            .height(260.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassBg)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Title section
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Water\nTracker",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Stay hydrated\nthroughout day",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassSubtle
                )
            }

            // Bottle + counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Counter
                Column {
                    Text(
                        text = "$glasses",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "of $goal\nglasses",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassAccent
                    )
                }

                // Visual bottle
                WaterBottle(fillFraction = fillFraction)
            }

            // + / – buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassBg)
                        .clickable { viewModel.removeWater() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Remove, contentDescription = "Remove",
                        tint = GlassAccent, modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                        .clickable { viewModel.addWater() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Add, contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ── Tiny bottle visualisation ───────────────────────────────────────

@Composable
private fun WaterBottle(fillFraction: Float) {
    Box(
        modifier = Modifier
            .width(36.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(GlassBg),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction = fillFraction.coerceIn(0f, 1f))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.50f))
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Digital Diet Insights Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun DigitalDietCard(insight: FeedInsightEntity?, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassBg)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        if (insight == null) {
            // Empty state
            Column {
                Text(
                    text = "Digital Diet",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "No data yet. Enable Digital Diet Monitor in Settings and browse social media to see insights.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassSubtle
                )
            }
        } else {
            Column {
                // Title
                Text(
                    text = "Digital Diet",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(16.dp))

                // Score + metrics side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Big wellness index score
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${"%.0f".format(insight.wellnessIndex)}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = when {
                                insight.wellnessIndex >= 70 -> Color(0xFF4CAF50)
                                insight.wellnessIndex >= 40 -> Color(0xFFFFC107)
                                else -> Color(0xFFEF5350)
                            }
                        )
                        Text(
                            text = "Wellness",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassAccent
                        )
                    }

                    // Vertical metrics
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DietMetricBar("Toxicity", insight.toxicityScore, Color(0xFFEF5350))
                        DietMetricBar("Addictiveness", insight.addictivenessScore, Color(0xFFFF9800))
                        DietMetricBar("Positivity", insight.positivityScore, Color(0xFF4CAF50))
                    }
                }

                // Recommendation
                if (insight.recommendation.isNotBlank() && insight.recommendation != "NO_ACTION") {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = insight.recommendation,
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun DietMetricBar(label: String, value: Float, color: Color) {
    val pct = (value * 100).toInt().coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "${label}Progress"
    )

    Column {
        Row(
            modifier = Modifier.width(160.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = GlassAccent
            )
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
        Spacer(Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .width(160.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = GlassBg,
        )
    }
}

// ── Rough sleep estimates (placeholder logic) ───────────────────────

private fun estimateEfficiency(durationMs: Long): Int {
    val hours = durationMs / 3_600_000.0
    return (hours / 8.0 * 100).toInt().coerceIn(0, 100)
}

private fun estimateDeep(durationMs: Long): Int {
    val hours = durationMs / 3_600_000.0
    return (hours * 2.8).toInt().coerceIn(0, 100)  // ~20-25 % of good sleep
}

private fun estimateRem(durationMs: Long): Int {
    val hours = durationMs / 3_600_000.0
    return (hours * 3.1).toInt().coerceIn(0, 100)  // ~25 % of good sleep
}
