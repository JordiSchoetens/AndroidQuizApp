package com.example.project_app_dev

import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat

private val NOTIFICATION_ID = 0

fun NotificationManager.sendNotification(messageBody: String, applicationContext: Context) {

    val largeIcon = BitmapFactory.decodeResource(applicationContext.resources, R.drawable.img)
    val builder = NotificationCompat.Builder(
        applicationContext,
        applicationContext.getString(R.string.channel_id)
    )
        .setSmallIcon(R.drawable.kwizznotification)
        .setLargeIcon(largeIcon)
        .setContentTitle(applicationContext.getString(R.string.notification_title))
        .setContentText(messageBody)
    notify(NOTIFICATION_ID, builder.build())
}
