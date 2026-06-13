package com.astrasos.police.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.astrasos.police.ui.theme.SeverityUtils
import com.astrasos.police.ui.theme.Typography

@Composable
fun SeverityBadge(
    severity: String,
    modifier: Modifier = Modifier
) {
    val color = SeverityUtils.severityColor(severity)
    Text(
        text = severity.uppercase(),
        style = Typography.labelSmall,
        color = Color.White,
        modifier = modifier
            .background(color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
