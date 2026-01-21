package com.BabyOPS.lifecalander

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.LocalDate

class DailyWallpaperWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val startDate = DateEngine.getOrCreateStartDate(applicationContext)
        val totalDays = UserPreferences.getTotalDays(applicationContext)

        val today = LocalDate.now()
        val ratingsMap = mutableMapOf<Int, Int>()

        for (i in 0 until totalDays) {
            val date = startDate.plusDays(i.toLong())
            if (date.isAfter(today)) break
            ratingsMap[i] =
                RatingStore.getRating(applicationContext, date.toString())
        }

        val palette = when (UserPreferences.getPalette(applicationContext)) {
            "classic" -> ColorPalettes.classic
            else -> ColorPalettes.slate
        }

        val renderConfig = RenderConfig(
            gridShape = UserPreferences.getGridShape(applicationContext),
            gridMetrics = UserPreferences
                .getGridDensity(applicationContext)
                .toMetrics()
        )

        val metrics = applicationContext.resources.displayMetrics
        val bitmap: Bitmap = WallpaperRenderer.generateBitmap(
            metrics.widthPixels,
            metrics.heightPixels,
            totalDays,
            ratingsMap,
            palette,
            renderConfig
        )

        val wallpaperManager = WallpaperManager.getInstance(applicationContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wallpaperManager.setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK
            )
        }

        val todayKey = today.toString()
        val todayRating =
            RatingStore.getRating(applicationContext, todayKey)

        if (todayRating == 0) {
            sendReminderNotification()
        }

        return Result.success()
    }

    private fun sendReminderNotification() {
        val channelId = "life_calendar_daily"

        val manager = applicationContext
            .getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Reflection",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_RATING", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("How was your day?")
            .setContentText("Tap to reflect and rate today.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
    }
}
