package com.astrasos.police.ui.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.data.model.Incident
import com.astrasos.police.data.repository.IncidentRepository
import com.astrasos.police.ui.components.AstraButton
import com.astrasos.police.ui.components.ButtonVariant
import com.astrasos.police.ui.theme.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CaseCard(
    incident: Incident,
    onClick: () -> Unit,
    onClaim: () -> Unit,
    onMapView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanType = IncidentRepository.cleanThreatType(incident.threat_type)
    val threatColor = SeverityUtils.threatColor(cleanType)
    val severityColor = SeverityUtils.severityColor(incident.severity_score)
    val threatIcon = threatIcon(cleanType)

    val statusColor = when (incident.status.uppercase()) {
        "RESPONDING" -> PrimaryBlue
        "RESOLVED" -> PrimaryGreen
        "FAILED" -> ElectricBlue
        else -> PrimaryYellow
    }

    // Parse stress score for display
    val stressVal = incident.stress_score
    val stressText = if (stressVal != null) "%.0f%%".format(stressVal * 100) else "—"
    val stressColor = when {
        stressVal == null -> TextMuted
        stressVal > 0.8 -> ElectricBlue
        stressVal > 0.5 -> PrimaryOrange
        else -> PrimaryGreen
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(2.dp, DividerColor, RoundedCornerShape(4.dp))
            .background(SurfaceColor)
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left color strip (thick — neo brutalism style)
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(if (cleanType == "UNKNOWN") TextMuted else threatColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // ── Header row ────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    if (cleanType == "UNKNOWN") TextMuted.copy(alpha = 0.15f)
                                    else threatColor.copy(alpha = 0.15f),
                                    RoundedCornerShape(4.dp)
                                )
                                .border(1.5.dp, if (cleanType == "UNKNOWN") TextMuted else threatColor, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = threatIcon,
                                contentDescription = null,
                                tint = if (cleanType == "UNKNOWN") TextMuted else threatColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (cleanType == "UNKNOWN") "ANALYZING…" else cleanType,
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            val timeStr = formatIncidentTime(incident.created_at)
                            val nameStr = incident.users?.full_name ?: "Unknown User"
                            Text(
                                text = "$nameStr • $timeStr",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    // Severity badge
                    Box(
                        modifier = Modifier
                            .background(severityColor, RoundedCornerShape(4.dp))
                            .border(1.5.dp, DividerColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = incident.severity_score.uppercase(),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ── Summary / transcript preview ──────────────────────
                val previewText = incident.threat_summary
                    ?: incident.transcript
                    ?: "Audio received — AI analysis in progress…"

                Text(
                    text = previewText,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ── Stats row ─────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatChip(
                        icon = Icons.Default.Person,
                        label = "${incident.victim_count} victim${if (incident.victim_count != 1) "s" else ""}",
                        color = if (incident.victim_count > 0) ElectricBlue else TextMuted
                    )
                    StatChip(
                        icon = Icons.Default.Favorite,
                        label = "Stress $stressText",
                        color = stressColor
                    )
                    // Status chip
                    Box(
                        modifier = Modifier
                            .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .border(1.dp, statusColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = incident.status.uppercase(),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = statusColor
                        )
                    }
                }

                // ── Services chips (if any) ──────────────────────────
                if (incident.services_needed.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        incident.services_needed.take(3).forEach { svc ->
                            val svcColor = when (svc.uppercase()) {
                                "POLICE" -> PrimaryBlue
                                "AMBULANCE", "MEDICAL" -> ElectricBlue
                                "FIRE" -> PrimaryOrange
                                else -> TextMuted
                            }
                            Box(
                                modifier = Modifier
                                    .background(svcColor.copy(alpha = 0.12f), RoundedCornerShape(50))
                                    .border(1.dp, svcColor, RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = svc.uppercase(),
                                    fontFamily = SpaceGrotesk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = svcColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── Action buttons ─────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AstraButton(
                        text = "VIEW DETAILS →",
                        onClick = onClaim,
                        modifier = Modifier.weight(1f)
                    )
                    AstraButton(
                        text = "MAP VIEW",
                        onClick = onMapView,
                        variant = ButtonVariant.OUTLINED,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(icon: ImageVector, label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            fontFamily = SpaceGrotesk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

private fun threatIcon(type: String): ImageVector = when (type.uppercase()) {
    "ASSAULT" -> Icons.Default.Warning
    "KIDNAP"  -> Icons.Default.Lock
    "FIRE"    -> Icons.Default.Whatshot
    "MEDICAL" -> Icons.Default.LocalHospital
    "ACCIDENT"-> Icons.Default.DirectionsCar
    "PANIC"   -> Icons.Default.SentimentVeryDissatisfied
    "FALSE_ALARM" -> Icons.Default.CheckCircle
    else -> Icons.Default.Help
}

private fun formatIncidentTime(timestamp: String?): String {
    if (timestamp == null) return ""
    return try {
        val instant = Instant.parse(timestamp)
        val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a").withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (e: Exception) {
        timestamp.take(16).replace("T", " ")
    }
}
