package com.example.mywishlistapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {

        val wishId = intent.getLongExtra("wishId", -1L)
        val title = intent.getStringExtra("title") ?: return
        val description = intent.getStringExtra("description") ?: ""
        val snoozeMinutes = intent.getIntExtra("snoozeMinutes", 5)

        val newTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000)

        AlarmScheduler.schedule(
            context = context,
            wishId = wishId,
            timeInMillis = newTime,
            title = title,
            description = description
        )
    }
}
