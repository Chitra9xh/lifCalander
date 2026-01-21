package com.BabyOPS.lifecalander

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*


@Composable
fun SettingsScreen(
    onRefreshWallpaper: () -> Unit,
    onExportWallpaper: () -> Unit
)
{
    val context = LocalContext.current
    val currentShape = UserPreferences.getGridShape(context)
    val currentDensity = UserPreferences.getGridDensity(context)

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Grid Shape")

        Text(
            text = if (currentShape == GridShape.CIRCLE) "● Circle (Selected)" else "● Circle",
            modifier = Modifier
                .clickable {
                    UserPreferences.setGridShape(context, GridShape.CIRCLE)
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text(
            text = if (currentShape == GridShape.SQUARE) "■ Square (Selected)" else "■ Square",
            modifier = Modifier
                .clickable {
                    UserPreferences.setGridShape(context, GridShape.SQUARE)
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text("Grid Density")

        DensityOption(
            label = "Compact",
            selected = currentDensity == GridDensity.COMPACT
        ) {
            UserPreferences.setGridDensity(context, GridDensity.COMPACT)
            onRefreshWallpaper()
        }

        DensityOption(
            label = "Balanced",
            selected = currentDensity == GridDensity.BALANCED
        ) {
            UserPreferences.setGridDensity(context, GridDensity.BALANCED)
            onRefreshWallpaper()
        }

        DensityOption(
            label = "Spacious",
            selected = currentDensity == GridDensity.SPACIOUS
        ) {
            UserPreferences.setGridDensity(context, GridDensity.SPACIOUS)
            onRefreshWallpaper()
        }
        DensityOption(
            label = "Super Compact",
            selected = currentDensity == GridDensity.SUPERCOMPACT
        ){
            UserPreferences.setGridDensity(context,density =GridDensity.SUPERCOMPACT)
            onRefreshWallpaper()
        }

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

        Text(
            "GitHub",
            modifier = Modifier
                .clickable {
                    UserPreferences.setPalette(context, "github")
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
            "30 Days",
            modifier = Modifier
                .clickable {
                    UserPreferences.setTotalDays(context, 30)
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text(
            "28 Days",
            modifier = Modifier
                .clickable {
                    UserPreferences.setTotalDays(context, 28)
                    onRefreshWallpaper()
                }
                .padding(8.dp)
        )

        Text(
            "180 Days",
            modifier = Modifier
                .clickable {
                    UserPreferences.setTotalDays(context, 180)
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

        Text(
            text = "Export Wallpaper",
            modifier = Modifier
                .clickable { onExportWallpaper() }
                .padding(top = 16.dp)
        )

    }
}

@Composable
private fun DensityOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = if (selected) "$label (Selected)" else label,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    )
}

