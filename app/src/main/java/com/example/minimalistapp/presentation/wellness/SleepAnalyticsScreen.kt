package com.example.minimalistapp.presentation.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

// ── reusable glass tokens ───────────────────────────────────────────
private val CardBg       = Color.White.copy(alpha = 0.82f)
private val CardOnBg     = Color(0xFF1A1A2E)
private val SubtleText   = Color(0xFF5A5A7A)
private val AccentOrange = Color(0xFFE8845E)
private val QualityRed   = Color(0xFFE85E5E)
private val BarColor     = Color(0xFFF5AD82)

@Composable
fun SleepAnalyticsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SleepAnalyticsViewModel = hiltViewModel()
) {
    val lastNight by viewModel.lastNight.collectAsState()
    val weekTrend by viewModel.weekTrend.collectAsState()
    val weeklyAvg by viewModel.weeklyAverage.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = 20.dp, bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ── Header ──────────────────────────────────────────────────
        item { Header(onBack = onBack) }

        // ── Last Night Card ─────────────────────────────────────────
        item {
            LastNightCard(
                efficiencyPct = viewModel.lastNightEfficiency,
                deepSleepPct  = viewModel.lastNightDeep,
                remSleepPct   = viewModel.lastNightRem,
                qualityLabel  = viewModel.lastNightQuality
            )
        }

        // ── 7-Day Trend Card ────────────────────────────────────────
        item { WeekTrendCard(days = weekTrend) }

        // ── Weekly Averages Card ────────────────────────────────────
        item {
            WeeklyAveragesCard(
                efficiencyPct = weeklyAvg.efficiencyPct,
                deepSleepPct  = weeklyAvg.deepSleepPct,
                remSleepPct   = weeklyAvg.remSleepPct,
                qualityLabel  = weeklyAvg.qualityLabel
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Header
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun Header(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = "Sleep Analytics",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Detailed sleep insights and trends",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.60f)
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Last Night Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun LastNightCard(
    efficiencyPct: Int,
    deepSleepPct: Int,
    remSleepPct: Int,
    qualityLabel: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBg)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Nightlight,
                    contentDescription = null,
                    tint = AccentOrange,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Last Night",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CardOnBg
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(value = "$efficiencyPct%", label = "Efficiency", color = AccentOrange)
                StatColumn(value = "$deepSleepPct%", label = "Deep\nSleep", color = AccentOrange)
                StatColumn(value = "$remSleepPct%", label = "REM\nSleep", color = AccentOrange)
                StatColumn(
                    value = qualityLabel,
                    label = "Quality",
                    color = if (qualityLabel == "Great" || qualityLabel == "Good") AccentOrange else QualityRed
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  7-Day Sleep Hours Trend
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WeekTrendCard(days: List<DaySleep>) {
    val maxHours = (days.maxOfOrNull { it.hoursSlept } ?: 10f).coerceAtLeast(1f)
    // Round up to nearest even number for cleaner axis labels
    val yMax = ((maxHours.toInt() / 2 + 1) * 2).coerceAtLeast(10)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBg)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.ShowChart,
                    contentDescription = null,
                    tint = AccentOrange,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "7-Day Sleep Hours Trend",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CardOnBg
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Sleep Hours by Day",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CardOnBg,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            // ── Chart area ──────────────────────────────────────────
            val chartHeight = 160.dp

            Row(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
                // Y-axis labels
                Column(
                    modifier = Modifier
                        .width(32.dp)
                        .height(chartHeight),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    for (v in yMax downTo 0 step 2) {
                        Text(
                            text = "${v}h",
                            style = MaterialTheme.typography.labelSmall,
                            color = SubtleText,
                            fontSize = 9.sp
                        )
                    }
                }

                // Bars
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(chartHeight),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEach { day ->
                        BarWithLabel(
                            hours = day.hoursSlept,
                            dayLabel = day.dayLabel,
                            maxHours = yMax.toFloat(),
                            chartHeight = chartHeight.value
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarWithLabel(
    hours: Float,
    dayLabel: String,
    maxHours: Float,
    chartHeight: Float
) {
    val fraction = (hours / maxHours).coerceIn(0f, 1f)
    val barHeightDp = (chartHeight * fraction).dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(32.dp)
    ) {
        // Value label on top of bar
        if (hours > 0f) {
            Text(
                text = "%.1f h".format(hours),
                style = MaterialTheme.typography.labelSmall,
                color = CardOnBg,
                fontSize = 8.sp
            )
        }

        Spacer(Modifier.weight(1f))

        // Bar
        if (hours > 0f) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(barHeightDp.coerceAtLeast(4.dp))
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(BarColor)
            )
        }

        Spacer(Modifier.height(4.dp))

        // Day label
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = CardOnBg,
            fontSize = 9.sp
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Weekly Averages Card
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun WeeklyAveragesCard(
    efficiencyPct: Int,
    deepSleepPct: Int,
    remSleepPct: Int,
    qualityLabel: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardBg)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = AccentOrange,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Weekly Averages",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CardOnBg
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(value = "$efficiencyPct%", label = "Efficiency", color = AccentOrange)
                StatColumn(value = "$deepSleepPct%", label = "Deep\nSleep", color = AccentOrange)
                StatColumn(value = "$remSleepPct%", label = "REM\nSleep", color = AccentOrange)
                StatColumn(
                    value = qualityLabel,
                    label = "Quality",
                    color = if (qualityLabel == "Great" || qualityLabel == "Good") AccentOrange else QualityRed
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  Shared stat column
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun StatColumn(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SubtleText,
            textAlign = TextAlign.Center
        )
    }
}
