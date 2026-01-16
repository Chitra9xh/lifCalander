package com.BabyOPS.lifecalander

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onRefreshWallpaper: () -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Color Palette")

        Text(
            "Slate",
            modifier = Modifier
                .clickable {
                    UserPreferences.setPalette(context, "slate")
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text(
            "Classic",
            modifier = Modifier
                .clickable {
                    UserPreferences.setPalette(context, "classic")
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text("Mode")

        Text(
            "100 Days",
            modifier = Modifier
                .clickable {
                    UserPreferences.setTotalDays(context, 100)
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text(
            "365 Days",
            modifier = Modifier
                .clickable {
                    UserPreferences.setTotalDays(context, 365)
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text(
            "Refresh Wallpaper",
            modifier = Modifier
                .clickable { onRefreshWallpaper() }
                .padding(top = 16.dp)
        )
    }
}
