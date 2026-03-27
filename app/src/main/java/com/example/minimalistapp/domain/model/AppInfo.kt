package com.example.minimalistapp.domain.model

import android.graphics.Bitmap

data class AppInfo(
    val packageName: String,
    val label: String,
    val iconBitmap: Bitmap? = null,
    val colorPalette: List<Int> = listOf(0xFFFFFFFF.toInt()),
    val openCount: Int = 0,
    val usageDurationMinutes: Long = 0
)
