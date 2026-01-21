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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.BabyOPS.lifecalander.ui.theme.LifeCalanderTheme
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }

        scheduleDailyWorker()
        updateWallpaper()

        val openedFromNotification =
            intent?.getBooleanExtra("OPEN_RATING", false) == true

        setContent {
            var forceShowRating by remember {
                mutableStateOf(openedFromNotification)
            }

            LifeCalanderTheme {

                SettingsScreen(
                    onRefreshWallpaper = { updateWallpaper() },
                    onExportWallpaper = { exportWallpaperToGallery() }
                )


                val todayKey = LocalDate.now().toString()
                val todayRating =
                    RatingStore.getRating(this@MainActivity, todayKey)

                if (
                    isAfterRatingTime() &&
                    (todayRating == 0 || forceShowRating)
                ) {
                    RatingDialog { selected ->
                        RatingStore.setRating(
                            this@MainActivity,
                            todayKey,
                            selected
                        )
                        forceShowRating = false
                        updateWallpaper()
                    }
                }
            }
        }
    }

    private fun isAfterRatingTime(): Boolean {
        return LocalTime.now().isAfter(LocalTime.of(20, 0))
    }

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

        val paletteKey = UserPreferences.getPalette(this)

        val palette = when (UserPreferences.getPalette(this)) {
            "classic" -> ColorPalettes.classic
            "github" -> ColorPalettes.github
            else -> ColorPalettes.slate
        }




        val renderConfig = RenderConfig(
            gridShape = UserPreferences.getGridShape(this),
            gridMetrics = UserPreferences
                .getGridDensity(this)
                .toMetrics()
        )

        val metrics = resources.displayMetrics
        val bitmap = WallpaperRenderer.generateBitmap(
            metrics.widthPixels,
            metrics.heightPixels,
            totalDays,
            ratingsMap,
            palette,
            renderConfig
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

    private fun exportWallpaperToGallery() {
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

        val renderConfig = RenderConfig(
            gridShape = UserPreferences.getGridShape(this),
            gridMetrics = UserPreferences
                .getGridDensity(this)
                .toMetrics()
        )

        val metrics = resources.displayMetrics
        val bitmap = WallpaperRenderer.generateBitmap(
            metrics.widthPixels,
            metrics.heightPixels,
            totalDays,
            ratingsMap,
            palette,
            renderConfig
        )

        val filename = "LifeCalendar_${System.currentTimeMillis()}.png"

        val values = android.content.ContentValues().apply {
            put(
                android.provider.MediaStore.Images.Media.DISPLAY_NAME,
                filename
            )
            put(
                android.provider.MediaStore.Images.Media.MIME_TYPE,
                "image/png"
            )
            put(
                android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/LifeCalendar"
            )
        }

        val uri = contentResolver.insert(
            android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        uri?.let {
            contentResolver.openOutputStream(it)?.use { output ->
                bitmap.compress(
                    android.graphics.Bitmap.CompressFormat.PNG,
                    100,
                    output
                )
            }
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
