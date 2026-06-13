package com.astrasos.police.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,        // incident_id + timestamp
    val type: String,
    val incidentId: String,
    val title: String,
    val body: String,
    val severity: String,
    val threatType: String,
    val isRead: Boolean = false,
    val receivedAt: Long = System.currentTimeMillis()
)
