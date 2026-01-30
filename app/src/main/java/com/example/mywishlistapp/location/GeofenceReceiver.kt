package com.example.mywishlistapp.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mywishlistapp.NotificationUtil
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return

        if (event.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            NotificationUtil.showNotification(
                context = context,
                title = "📍 Location Reminder",
                message = "You reached the location for your wish!"
            )
        }
    }
}
