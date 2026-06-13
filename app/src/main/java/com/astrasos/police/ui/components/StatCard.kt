package com.astrasos.police.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.ui.theme.SpaceGrotesk
import com.astrasos.police.ui.theme.SurfaceDark
import com.astrasos.police.ui.theme.TextMuted
import com.astrasos.police.ui.theme.Typography

@Composable
fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SurfaceDark, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label,
            style = Typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
        )
        Text(
            text = value,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = valueColor
        )
    }
}
