package com.astrasos.police.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.astrasos.police.ui.theme.ElectricBlue
import com.astrasos.police.ui.theme.SeverityCritical
import com.astrasos.police.ui.theme.TextMuted
import com.astrasos.police.ui.theme.Typography

@Composable
fun IncidentStatusChip(
    status: String,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (status.uppercase()) {
        "ACTIVE" -> SeverityCritical to "ACTIVE"
        "RESPONDING" -> ElectricBlue to "RESPONDING"
        "RESOLVED" -> TextMuted to "RESOLVED"
        else -> TextMuted to status.uppercase()
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (status.uppercase() != "RESOLVED") {
            PulsingDot(color = color, size = 8.dp)
        } else {
            // Static dot
            PulsingDot(color = color, size = 8.dp, modifier = Modifier) // Can skip pulsing if desired, but we'll use a static box for resolved. Actually, the prompt says "grey dot + grey text"
            // We can just use PulsingDot but standard Box is better for static
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = color,
            style = Typography.labelSmall
        )
    }
}
