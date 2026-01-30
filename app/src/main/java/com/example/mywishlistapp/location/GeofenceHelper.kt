package com.example.mywishlistapp.location

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.*

class GeofenceHelper(private val context: Context) {

    private val geofencingClient =
        LocationServices.getGeofencingClient(context)

    private val pendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceReceiver::class.java)
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun addGeofence(
        wishId: Long,
        lat: Double,
        lng: Double,
        radius: Float
    ) {
        val geofence = Geofence.Builder()
            .setRequestId(wishId.toString())
            .setCircularRegion(lat, lng, radius)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        geofencingClient.addGeofences(request, pendingIntent)
            .addOnSuccessListener {
                // optional log
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    fun removeGeofence(wishId: Long) {
        geofencingClient.removeGeofences(listOf(wishId.toString()))
    }
}
