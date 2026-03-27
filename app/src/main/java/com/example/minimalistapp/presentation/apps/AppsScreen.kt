package com.example.minimalistapp.presentation.apps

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

// ── App name typography ─────────────────────────────────────────────
private val AppNameStyle = TextStyle(
    fontSize = 22.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.3.sp,
    lineHeight = 28.sp
)

@Composable
fun AppsScreen(
    modifier: Modifier = Modifier,
    viewModel: AppsViewModel = hiltViewModel()
) {
    val apps by viewModel.filteredApps.collectAsState()
    val query by viewModel.searchQuery.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp, end = 0.dp,     // tight to right edge
            top = 24.dp, bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp)  // conjoined tiles
    ) {
        // ── Search bar ──────────────────────────────────────────────
        item {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchQuery,
                placeholder = {
                    Text(
                        "Search apps…",
                        color = Color.White.copy(alpha = 0.40f)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedContainerColor = Color.White.copy(alpha = 0.12f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.12f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp)  // search bar keeps some right margin
            )
        }

        // ── Section header ──────────────────────────────────────────
        item {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Apps",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
        }

        // ── App tiles ───────────────────────────────────────────────
        items(apps, key = { it.packageName }) { app ->

            // Raw colors — true to app icon, bright, no muting
            val rawColors = remember(app.colorPalette) {
                app.colorPalette.map { Color(it) }
            }

            val primaryColor = rawColors.first()

            // Per-character coloring: distribute palette colors across letters
            val coloredText = remember(app.label, rawColors) {
                buildAnnotatedString {
                    val colors = rawColors
                    val text = app.label
                    val charsPerColor = (text.length.toFloat() / colors.size).let {
                        if (it < 1f) 1f else it
                    }
                    text.forEachIndexed { i, char ->
                        val colorIndex = (i / charsPerColor).toInt().coerceIn(0, colors.lastIndex)
                        withStyle(SpanStyle(color = colors[colorIndex])) {
                            append(char)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.White.copy(alpha = 0.03f),
                        shape = RectangleShape
                    )
                    .clickable { viewModel.launchApp(app.packageName) }
            ) {
                // Left accent rail
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(60.dp)
                        .background(primaryColor)
                )

                // Text content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = coloredText,
                        style = AppNameStyle
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Opened ${app.openCount} times · ${formatDuration(app.usageDurationMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.50f)
                    )
                }
            }
        }
    }
}

private fun formatDuration(minutes: Long): String = when {
    minutes < 1  -> "< 1m"
    minutes < 60 -> "${minutes}m"
    else         -> "${minutes / 60}h ${minutes % 60}m"
}
