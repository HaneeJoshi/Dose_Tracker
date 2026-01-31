package com.hanee.medicinereminder.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.app.PendingIntent
import android.app.NotificationManager
import android.app.NotificationChannel
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.hanee.medicinereminder.R

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        Log.d("ALARM_TEST", "Alarm RECEIVED")

        val medicineId = intent.getStringExtra("medicineId") ?: return

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // ✅ CREATE CHANNEL FIRST (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "medicine_alarm",
                "Medicine Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
                setBypassDnd(true)
                setSound(
                    Settings.System.DEFAULT_ALARM_ALERT_URI,
                    null
                )
            }
            manager.createNotificationChannel(channel)
        }

        // Intent to open AlarmActivity
        val openIntent = Intent(context, AlarmActivity::class.java).apply {
            putExtra("medicineId", medicineId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            medicineId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // ✅ BUILD NOTIFICATION
        val notification = NotificationCompat.Builder(context, "medicine_alarm")
            .setSmallIcon(R.drawable.ic_pill)
            .setContentTitle("Medicine Reminder")
            .setContentText("Time to take your medicine")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(Settings.System.DEFAULT_ALARM_ALERT_URI)
            .setFullScreenIntent(pendingIntent, true) // 🔥 IMPORTANT FOR ALARM
            .build()

        manager.notify(medicineId.hashCode(), notification)
    }
}
