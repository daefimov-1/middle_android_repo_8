package ru.yandexpraktikum.blechat

import android.app.Application
import android.app.NotificationManager
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.HiltAndroidApp

private const val CHANNEL_ID = "channel_id"

@HiltAndroidApp
class BleChat : Application() {

    override fun onCreate() {
        super.onCreate()
        setUpNotificationsChannel()
    }

    private fun setUpNotificationsChannel() {
        val channelWithMessages =
            NotificationChannelCompat.Builder(
                /* id = */ CHANNEL_ID,
                /* importance = */ NotificationManager.IMPORTANCE_DEFAULT
            )
                .setName(getString(R.string.ble_messages))
                .build()
        val notificationManager = NotificationManagerCompat.from(this)
        notificationManager.createNotificationChannel(channelWithMessages)
    }
}