package com.BabyOPS.lifecalander
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.WallpaperManager
import android.content.Context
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

        // --- Date logic ---
        val startDate = DateEngine.getOrCreateStartDate(applicationContext)
        val totalDays = 100

        val today = LocalDate.now()
        val ratingsMap = mutableMapOf<Int, Int>()

        for (i in 0 until totalDays) {
            val date = startDate.plusDays(i.toLong())
            if (date.isAfter(today)) break
            ratingsMap[i] =
                RatingStore.getRating(applicationContext, date.toString())
        }

        // --- Render wallpaper ---
        val metrics = applicationContext.resources.displayMetrics
        val bitmap: Bitmap = WallpaperRenderer.generateBitmap(
            metrics.widthPixels,
            metrics.heightPixels,
            totalDays,
            ratingsMap,
            ColorPalettes.slate
        )
        sendReminderNotification()


        val wallpaperManager = WallpaperManager.getInstance(applicationContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wallpaperManager.setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK
            )
        }

        // --- Notify user if today is unrated ---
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

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("How was your day?")
            .setContentText("Tap to reflect and rate today.")
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
    }
}
