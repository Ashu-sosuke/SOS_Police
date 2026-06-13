package com.astrasos.police.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astrasos.police.data.local.NotificationEntity
import com.astrasos.police.ui.components.PulsingDot
import com.astrasos.police.ui.theme.*
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationItem(
    notification: NotificationEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnread = !notification.isRead
    val severityColor = SeverityUtils.severityColor(notification.severity)

    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val timeString = dateFormat.format(Date(notification.receivedAt))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(if (isUnread) SurfaceDark else SurfaceElevated, RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = if (isUnread) severityColor.copy(alpha = 0.5f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (isUnread) {
            PulsingDot(color = severityColor, modifier = Modifier.padding(top = 6.dp))
            Spacer(modifier = Modifier.width(12.dp))
        } else {
            Box(modifier = Modifier.width(20.dp)) // spacer to align
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    style = Typography.titleMedium.copy(
                        fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isUnread) TextPrimary else TextSecondary
                )
                Text(
                    text = timeString,
                    style = Typography.bodySmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notification.body,
                style = Typography.bodyMedium,
                color = if (isUnread) TextPrimary else TextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap to view case →",
                style = Typography.labelSmall,
                color = ElectricBlue
            )
        }
    }
}
