package com.holiday.travel

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Fitur perangkat P12: notifikasi lokal dan lokasi terakhir. Kamera ada di layar ulasan. */
internal object Device {
    private const val CHANNEL = "perjalanan"

    /** Koordinat pusat kota katalog, untuk mencari kota terdekat dari lokasi HP. */
    val cityCenters = mapOf(
        "lbj" to (-8.4964 to 119.8877), "ubd" to (-8.5069 to 115.2625), "yog" to (-7.7956 to 110.3695),
        "bdg" to (-6.9175 to 107.6191), "jkt" to (-6.2088 to 106.8456), "mlg" to (-7.9666 to 112.6326),
        "sby" to (-7.2575 to 112.7521)
    )

    fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Pesanan dan perjalanan", NotificationManager.IMPORTANCE_DEFAULT))
    }

    fun canNotify(context: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun notify(context: Context, id: Int, title: String, text: String) {
        if (!canNotify(context)) return
        val open = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE)
        val note = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_tiket)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, note)
    }

    fun hasLocation(context: Context) =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun lastLocation(context: Context): Location? {
        if (!hasLocation(context)) return null
        val manager = context.getSystemService(LocationManager::class.java)
        return manager.getProviders(true)
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    /** Kota katalog terdekat dan jaraknya dalam km. */
    fun nearestCity(location: Location): Pair<String, Int> {
        val distance = FloatArray(1)
        return cityCenters.map { (id, point) ->
            Location.distanceBetween(location.latitude, location.longitude, point.first, point.second, distance)
            id to (distance[0] / 1000).toInt()
        }.minBy { it.second }
    }
}
