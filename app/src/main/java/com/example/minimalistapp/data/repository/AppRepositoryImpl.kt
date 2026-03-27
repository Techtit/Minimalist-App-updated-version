package com.example.minimalistapp.data.repository

import android.annotation.SuppressLint
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.getSystemService
import androidx.palette.graphics.Palette
import com.example.minimalistapp.domain.model.AppInfo
import com.example.minimalistapp.domain.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor(
    private val context: Context
) : AppRepository {

    private val pm: PackageManager get() = context.packageManager

    @SuppressLint("QueryPermissionsNeeded")
    override suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {

        val usageMap = queryUsageStats()

        val apps = mutableListOf<AppInfo>()
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        for (app in packages) {
            pm.getLaunchIntentForPackage(app.packageName) ?: continue

            val label = pm.getApplicationLabel(app).toString()
            val icon = pm.getApplicationIcon(app.packageName)
            val bitmap = drawableToBitmap(icon)
            val colors = extractColorPalette(bitmap)
            val usage = usageMap[app.packageName]

            apps.add(
                AppInfo(
                    packageName = app.packageName,
                    label = label,
                    iconBitmap = bitmap,
                    colorPalette = colors,
                    openCount = usage?.first ?: 0,
                    usageDurationMinutes = usage?.second ?: 0
                )
            )
        }

        apps.sortedBy { it.label.lowercase() }
    }

    // ── Helpers ──────────────────────────────────────────────────────

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val w = drawable.intrinsicWidth.coerceAtLeast(1)
        val h = drawable.intrinsicHeight.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        return bitmap
    }

    /**
     * Extracts up to 3 distinct colours from the icon for gradient text.
     * Priority: vibrant → lightVibrant → dominant → muted → darkVibrant.
     * Falls back to a single white if nothing is found.
     */
    private fun extractColorPalette(bitmap: Bitmap): List<Int> {
        val palette = Palette.from(bitmap).generate()

        val candidates = listOfNotNull(
            palette.vibrantSwatch?.rgb,
            palette.lightVibrantSwatch?.rgb,
            palette.dominantSwatch?.rgb,
            palette.mutedSwatch?.rgb,
            palette.darkVibrantSwatch?.rgb
        ).distinct().take(3)

        return candidates.ifEmpty { listOf(0xFFFFFFFF.toInt()) }
    }

    private fun queryUsageStats(): Map<String, Pair<Int, Long>> {
        val usm = context.getSystemService<UsageStatsManager>() ?: return emptyMap()
        val end = System.currentTimeMillis()
        val start = end - 24 * 60 * 60 * 1000L

        return try {
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            stats?.associate { stat ->
                stat.packageName to Pair(
                    stat.totalTimeInForeground.let { 1.coerceAtLeast((it / 120_000).toInt()) },
                    stat.totalTimeInForeground / 60_000
                )
            } ?: emptyMap()
        } catch (_: SecurityException) {
            emptyMap()
        }
    }
}