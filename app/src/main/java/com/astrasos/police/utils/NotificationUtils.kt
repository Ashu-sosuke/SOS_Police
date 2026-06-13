package com.astrasos.police.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.astrasos.police.data.model.Incident

object NotificationUtils {

    private const val CHANNEL_ID = "astrasos_police_incidents"
    private const val CHANNEL_NAME = "Emergency Incidents"
    private const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for new emergency incidents"
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showIncidentNotification(context: Context, incident: Incident) {
        val type = incident.threat_type ?: "UNKNOWN"
        val severity = incident.severity_score
        
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("New Incident: $type")
            .setContentText("Severity: $severity - ${incident.threat_summary ?: "No summary"}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID + incident.id.hashCode() % 1000, builder.build())
    }
}
