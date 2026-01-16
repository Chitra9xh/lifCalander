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
import com.BabyOPS.lifecalander.ui.theme.LifeCalanderTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Date engine
        val startDate = DateEngine.getOrCreateStartDate(this)
        val totalDays = 100

        val today = LocalDate.now()
        val ratingsMap = mutableMapOf<Int, Int>()

        for (i in 0 until totalDays) {
            val date = startDate.plusDays(i.toLong())
            if (date.isAfter(today)) break
            ratingsMap[i] = RatingStore.getRating(this, date.toString())
        }

        // Render wallpaper
        val metrics = resources.displayMetrics
        val bitmap = WallpaperRenderer.generateBitmap(
            metrics.widthPixels,
            metrics.heightPixels,
            totalDays,
            ratingsMap,
            ColorPalettes.slate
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

        // Minimal UI + rating prompt
        setContent {
            LifeCalanderTheme {
                val todayKey = today.toString()
                val todayRating = RatingStore.getRating(this@MainActivity, todayKey)

                if (todayRating == 0) {
                    RatingDialog { selected ->
                        RatingStore.setRating(this@MainActivity, todayKey, selected)
                        recreate()
                    }
                }
            }
        }
    }
}

/* ---------------------------------------------------------
   RATING DIALOG (THIS WAS MISSING — NOW FIXED)
   --------------------------------------------------------- */

@Composable
fun RatingDialog(onSelect: (Int) -> Unit) {
    AlertDialog(
        onDismissRequest = {}, // force user to choose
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
