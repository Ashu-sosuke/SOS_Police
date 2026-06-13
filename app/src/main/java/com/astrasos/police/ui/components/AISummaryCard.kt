package com.astrasos.police.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.ui.theme.DividerColor
import com.astrasos.police.ui.theme.SurfaceColor
import com.astrasos.police.ui.theme.TextPrimary
import com.astrasos.police.ui.theme.TextSecondary
import com.astrasos.police.ui.theme.Typography
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Composable
fun AISummaryCard(
    aiSummary: JsonElement?,
    modifier: Modifier = Modifier
) {
    if (aiSummary == null) return

    val jsonObj = try {
        aiSummary.jsonObject
    } catch (e: Exception) {
        null
    }

    if (jsonObj == null) return

    val type = jsonObj["emergency_type"]?.jsonPrimitive?.content ?: "Unknown"
    val severity = jsonObj["severity"]?.jsonPrimitive?.content ?: "Unknown"
    val victimStatus = jsonObj["victim_status"]?.jsonPrimitive?.content ?: ""
    val locationDetail = jsonObj["location_detail"]?.jsonPrimitive?.content ?: ""
    val suspect = jsonObj["suspect_description"]?.jsonPrimitive?.content ?: ""

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 0.dp,
                shape = RoundedCornerShape(0.dp)
            )
            .background(SurfaceColor)
            .border(4.dp, DividerColor)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "AI INTELLIGENCE REPORT",
                style = Typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(text = "Type: $type", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = "Severity: $severity", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            if (victimStatus.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Victim Status: $victimStatus", color = TextSecondary, fontSize = 14.sp)
            }
            if (locationDetail.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Location Detail: $locationDetail", color = TextSecondary, fontSize = 14.sp)
            }
            if (suspect.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Suspect: $suspect", color = TextSecondary, fontSize = 14.sp)
            }
        }
    }
}
