package com.example.mob_kv

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

object NotificationHelper {

    private const val CHANNEL_ID = "highscore_channel"
    private const val NOTIF_ID = 1001

    @RequiresApi(Build.VERSION_CODES.O)
    fun notifyNewHighscore(
        context: Context,
        username: String,
        newScore: Int,
        oldScore: Int
    ) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Highscore Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as
                NotificationManager
        notificationManager.createNotificationChannel(channel)

        val title = "🏆 New highscore, $username!"
        val text = if (oldScore > 0) {
            "You beat a record: $newScore points (previously: $oldScore)"
        } else {
            "Your first record: $newScore points!"
        }

        val largeIcon = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.trophy
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_trophy)
            .setLargeIcon(largeIcon)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIF_ID, notification)
    }
}