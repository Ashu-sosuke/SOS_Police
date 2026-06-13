package com.astrasos.police.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.astrasos.police.ui.theme.SeverityUtils
import com.astrasos.police.ui.theme.Typography

@Composable
fun ThreatChip(
    threat: String,
    modifier: Modifier = Modifier
) {
    val color = SeverityUtils.threatColor(threat)
    Row(
        modifier = modifier
            .border(1.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = color
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = threat.uppercase(),
            style = Typography.labelSmall,
            color = color
        )
    }
}
