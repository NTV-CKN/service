package com.infix.relearnservice

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class BroadcastShotNotification : BroadcastReceiver() {
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(p0: Context?, p1: Intent?) {
        if (p0 == null) return
        val intent = Intent(p0, ContentNotification::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(p0, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(p0, "AlarmManager")
        notification
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Hey, AlarmManager!")
            .setContentText("This is notification send from BroadcastShotNotification class!")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)

        NotificationManagerCompat.from(p0).notify("alarm", 123, notification.build())
    }
}