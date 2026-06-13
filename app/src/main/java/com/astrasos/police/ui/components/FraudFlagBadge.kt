package com.astrasos.police.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.ui.theme.DividerColor
import com.astrasos.police.ui.theme.ElectricBlue
import com.astrasos.police.ui.theme.TextPrimary
import com.astrasos.police.ui.theme.Typography

@Composable
fun FraudFlagBadge(
    isFraud: Boolean,
    confidence: Double?,
    modifier: Modifier = Modifier
) {
    if (!isFraud) return

    val confText = if (confidence != null) " (${(confidence * 100).toInt()}%)" else ""

    Box(
        modifier = modifier
            .background(ElectricBlue)
            .border(2.dp, DividerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "SUSPECTED FAKE SOS$confText",
            style = Typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = TextPrimary
            )
        )
    }
}
