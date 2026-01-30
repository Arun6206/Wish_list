package com.example.mywishlistapp

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class WishReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val wishId = intent.getLongExtra("wishId", -1L)

        val title = intent.getStringExtra("title") ?: "Wish Reminder"
        val description = intent.getStringExtra("description") ?: "Your wish is due"

        // 🔹 Snooze Intent
        val snoozeIntent = Intent(context, SnoozeReceiver::class.java).apply {
            putExtra("wishId", wishId)
            putExtra("title", title)
            putExtra("description", description)
            putExtra("snoozeMinutes", 10)
        }

        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            wishId.toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 🔔 Notification
        val notification = NotificationCompat.Builder(
            context,
            NotificationUtil.CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(
                android.R.drawable.ic_lock_idle_alarm,
                "Snooze 10 min",
                snoozePendingIntent
            )
            .setAutoCancel(true)
            .build()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

    }
}
