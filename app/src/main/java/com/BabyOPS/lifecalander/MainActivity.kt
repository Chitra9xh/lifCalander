package com.BabyOPS.lifecalander

import android.app.WallpaperManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.BabyOPS.lifecalander.ui.theme.LifeCalanderTheme
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }

        // Automation
        scheduleDailyWorker()

        // Initial wallpaper update
        updateWallpaper()

        val openRatingFromNotification =
            intent?.getBooleanExtra("OPEN_RATING", false) == true


        // UI
        setContent {
            LifeCalanderTheme {

                SettingsScreen(
                    onRefreshWallpaper = {
                        updateWallpaper()
                    }
                )

                val todayKey = LocalDate.now().toString()
                val todayRating = RatingStore.getRating(this@MainActivity, todayKey)

                if (todayRating == 0 || openRatingFromNotification) {
                    RatingDialog { selected ->
                        RatingStore.setRating(this@MainActivity, todayKey, selected)
                        updateWallpaper()
                    }
                }
            }
        }

        intent?.removeExtra("OPEN_RATING")

    }

    /** Single source of truth for wallpaper updates */
    private fun updateWallpaper() {
        val startDate = DateEngine.getOrCreateStartDate(this)
        val totalDays = UserPreferences.getTotalDays(this)

        val today = LocalDate.now()
        val ratingsMap = mutableMapOf<Int, Int>()

        for (i in 0 until totalDays) {
            val date = startDate.plusDays(i.toLong())
            if (date.isAfter(today)) break
            ratingsMap[i] = RatingStore.getRating(this, date.toString())
        }

        val palette = when (UserPreferences.getPalette(this)) {
            "classic" -> ColorPalettes.classic
            else -> ColorPalettes.slate
        }

        val metrics = resources.displayMetrics
        val bitmap = WallpaperRenderer.generateBitmap(
            metrics.widthPixels,
            metrics.heightPixels,
            totalDays,
            ratingsMap,
            palette
        )

        val wallpaperManager = WallpaperManager.getInstance(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wallpaperManager.setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK
            )
        }
    }

    private fun scheduleDailyWorker() {
        if (!UserPreferences.isAutomationEnabled(this)) return

        val workRequest =
            PeriodicWorkRequestBuilder<DailyWallpaperWorker>(
                1, TimeUnit.DAYS
            ).build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "LifeCalendarDailyWork",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
    }
}

/* ---------------- Rating Dialog ---------------- */

@Composable
fun RatingDialog(onSelect: (Int) -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("How was your day?") },
        text = {
            Row {
                for (i in 1..4) {
                    Text(
                        text = i.toString(),
                        modifier = Modifier
                            .padding(12.dp)
                            .clickable { onSelect(i) }
                    )
                }
            }
        },
        confirmButton = {}
    )
}
