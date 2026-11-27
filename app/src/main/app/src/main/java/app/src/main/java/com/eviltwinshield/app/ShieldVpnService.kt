package com.eviltwinshield.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.IBinder
import android.content.pm.ServiceInfo

class ShieldVpnService : VpnService() {

    private var vpnInterface: android.os.ParcelFileDescriptor? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {
            ACTION_STOP -> {
                stopIsolation()
                return START_NOT_STICKY
            }

            ACTION_START -> {
                startForegroundSafely()
                startIsolation()
            }
        }

        return START_NOT_STICKY
    }

    private fun startForegroundSafely() {
        val channelId = "evil_twin_shield_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Evil Twin Shield",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Evil Twin Shield")
            .setContentText("Isolasi jaringan sedang aktif")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                1,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1, notification)
        }
    }

    private fun startIsolation() {
        try {
            vpnInterface?.close()

            vpnInterface = Builder()
                .setSession("Evil Twin Shield Isolation")
                .addAddress("10.10.10.2", 32)
                .addRoute("0.0.0.0", 0)
                .establish()

        } catch (e: Exception) {
            stopIsolation()
        }
    }

    private fun stopIsolation() {
        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        }

        vpnInterface = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopIsolation()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return super.onBind(intent)
    }

    companion object {
        const val ACTION_START =
            "com.eviltwinshield.app.START_ISOLATION"

        const val ACTION_STOP =
            "com.eviltwinshield.app.STOP_ISOLATION"
    }
}
