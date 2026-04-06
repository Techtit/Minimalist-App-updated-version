package com.example.minimalistapp.presentation.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.minimalistapp.presentation.components.WeatherCard
import com.example.minimalistapp.presentation.theme.LocalPhase
import com.example.minimalistapp.presentation.theme.TimePhase
import com.example.minimalistapp.presentation.weather.WeatherUiState
import com.example.minimalistapp.presentation.weather.WeatherViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    onWellnessClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    weatherViewModel: WeatherViewModel = hiltViewModel()
) {
    val time by viewModel.timeString.collectAsState()
    val date by viewModel.dateString.collectAsState()
    val sleepSession by viewModel.latestSleep.collectAsState()
    val phase = LocalPhase.current
    val weatherState by weatherViewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // ── Greeting ────────────────────────────────────────────────
        Text(
            text = greetingForPhase(phase),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )

        Spacer(Modifier.height(8.dp))

        // ── Clock ───────────────────────────────────────────────────
        Text(
            text = time,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Thin,
                letterSpacing = 2.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = date,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
        )

        Spacer(Modifier.height(16.dp))

        // ── Weather Card ─────────────────────────────────────────────
        when (val ws = weatherState) {
            is WeatherUiState.Success -> {
                WeatherCard(
                    city = ws.city,
                    temp = ws.temp,
                    condition = ws.condition
                )
            }
            is WeatherUiState.Error -> {
                Text(
                    text = ws.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
            WeatherUiState.Loading -> { }
        }

        Spacer(Modifier.height(40.dp))

        // ── Sleep card ──────────────────────────────────────────────
        sleepSession?.let { session ->
            val minutes = session.durationMillis / 60_000
            Text(
                text = "Estimated Sleep",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$minutes min",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
        } ?: Text(
            text = "No sleep detected yet",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        Spacer(Modifier.height(40.dp))
        
        // ── Digital Diet Insights ───────────────────────────────────
        val insight by viewModel.latestInsight.collectAsState()
        
        insight?.let { currentInsight ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onWellnessClick() },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Digital Diet Insights",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Score: ${"%.1f".format(currentInsight.wellnessIndex)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Toxicity: ${(currentInsight.toxicityScore * 100).toInt()}% • Positivity: ${(currentInsight.positivityScore * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = currentInsight.recommendation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        } ?: Text(
            text = "No Digital Diet insights yet",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )
    }
}

private fun greetingForPhase(phase: TimePhase): String = when (phase) {
    TimePhase.Morning   -> "Good Morning"
    TimePhase.Afternoon -> "Good Afternoon"
    TimePhase.Evening   -> "Good Evening"
    TimePhase.Night     -> "Good Night"
}