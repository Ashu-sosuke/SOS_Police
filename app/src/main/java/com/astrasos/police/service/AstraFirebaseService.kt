package com.astrasos.police.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.astrasos.police.MainActivity
import com.astrasos.police.data.local.AppDatabase
import com.astrasos.police.data.local.NotificationEntity
import com.astrasos.police.data.remote.SupabaseClientProvider
import com.astrasos.police.ui.theme.SeverityUtils
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class AstraFirebaseService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val type = data["type"] ?: return
        val incidentId = data["incident_id"] ?: return
        val title = data["title"] ?: "New Alert"
        val body = data["body"] ?: ""
        val severity = data["severity"] ?: "LOW"
        val threatType = data["threat_type"] ?: "UNKNOWN"

        val dao = AppDatabase.getDatabase(applicationContext).notificationDao()
        val id = UUID.randomUUID().toString()

        CoroutineScope(Dispatchers.IO).launch {
            dao.insert(
                NotificationEntity(
                    id = id,
                    type = type,
                    incidentId = incidentId,
                    title = title,
                    body = body,
                    severity = severity,
                    threatType = threatType
                )
            )
        }

        if (type == "NEW_INCIDENT") {
            val isCritical = severity == "CRITICAL" || severity == "HIGH"
            showNotification(incidentId, title, body, isCritical = isCritical)
        } else if (type == "SEVERITY_UPGRADE") {
            showNotification(incidentId, title, body, isCritical = false)
        }
    }

    private fun showNotification(incidentId: String, title: String, body: String, isCritical: Boolean) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("astrapolice://case/$incidentId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, "astra_police_alerts")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (isCritical) {
            builder.setFullScreenIntent(pendingIntent, true)
            builder.setVibrate(longArrayOf(0, 300, 200, 300))
        }

        notificationManager.notify(incidentId.hashCode(), builder.build())
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClientProvider.client
                val user = supabase.auth.currentUserOrNull()
                if (user != null) {
                    supabase.postgrest["officers"].update(
                        { set("fcm_token", token) }
                    ) {
                        filter { eq("id", user.id) }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
