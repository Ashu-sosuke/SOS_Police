package com.astrasos.police.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object SeverityUtils {
    fun severityColor(severity: String): Color {
        return when (severity.uppercase()) {
            "CRITICAL" -> SeverityCritical
            "HIGH" -> SeverityHigh
            "MEDIUM" -> SeverityMedium
            "LOW" -> SeverityLow
            else -> TextMuted
        }
    }

    fun threatColor(threat: String): Color {
        return when (threat.uppercase()) {
            "ASSAULT" -> ThreatAssault
            "KIDNAP" -> ThreatKidnap
            "FIRE" -> ThreatFire
            "MEDICAL" -> ThreatMedical
            "ACCIDENT" -> ThreatAccident
            "PANIC" -> ThreatPanic
            "FALSE_ALARM" -> ThreatFalseAlarm
            else -> TextMuted
        }
    }

    fun severityIcon(severity: String): ImageVector {
        return when (severity.uppercase()) {
            "CRITICAL" -> Icons.Default.Error
            "HIGH" -> Icons.Default.Warning
            "MEDIUM" -> Icons.Default.Info
            "LOW" -> Icons.Default.CheckCircle
            else -> Icons.Default.Info
        }
    }
}
