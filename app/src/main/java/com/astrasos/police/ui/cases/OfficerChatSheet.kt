package com.astrasos.police.ui.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.ui.theme.AppBackground
import com.astrasos.police.ui.theme.PrimaryBlue
import com.astrasos.police.ui.theme.SurfaceColor
import com.astrasos.police.ui.theme.SurfaceDark
import com.astrasos.police.ui.theme.TextMuted
import com.astrasos.police.ui.theme.TextPrimary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficerChatSheet(
    incidentId: String,
    viewModel: OfficerChatViewModel,
    onDismiss: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(incidentId) {
        viewModel.loadChat(incidentId)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppBackground,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.fillMaxHeight(0.85f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "SILENT CHAT — DISPATCH & VICTIM",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            
            Divider(color = SurfaceColor)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    CompactChatBubble(msg)
                }
            }

            // Quick Replies Bar
            Surface(
                color = SurfaceColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val replies = listOf("ETA 2 MINS", "ON SCENE", "SUSPECT SECURED")
                    replies.forEach { reply ->
                        Button(
                            onClick = { viewModel.sendQuickReply(incidentId, reply) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(reply, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun CompactChatBubble(message: ChatMessage) {
    val isVictim = message.sender_type == "victim"
    val isSystem = message.sender_type == "system"
    val isOfficer = message.sender_type == "officer"
    
    val alignment = when {
        isOfficer -> Alignment.CenterEnd
        isSystem -> Alignment.Center
        else -> Alignment.CenterStart
    }
    
    val bgColor = when {
        isSystem -> Color.Transparent
        isOfficer -> PrimaryBlue.copy(alpha = 0.2f)
        isVictim -> Color(0xFFEF4444).copy(alpha = 0.2f)
        else -> SurfaceDark
    }
    
    val borderColor = when {
        isSystem -> Color.Transparent
        isOfficer -> PrimaryBlue
        isVictim -> Color(0xFFEF4444)
        else -> SurfaceColor
    }

    val senderName = when {
        isSystem -> "SYSTEM"
        isVictim -> "VICTIM"
        isOfficer -> "YOU"
        else -> "DISPATCHER"
    }
    
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    val time = try {
        val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(message.sent_at)
        date?.let { timeFormatter.format(it) } ?: ""
    } catch (e: Exception) { "" }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Column(
            horizontalAlignment = if (isOfficer) Alignment.End else Alignment.Start
        ) {
            if (!isSystem) {
                Text(
                    text = senderName,
                    fontSize = 10.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
                )
            }
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = message.message_text ?: message.quick_action ?: "",
                    color = if (isSystem) TextMuted else TextPrimary,
                    fontSize = if (isSystem) 11.sp else 13.sp,
                    fontWeight = if (isSystem) FontWeight.Normal else FontWeight.Medium
                )
            }
            
            if (!isSystem) {
                Text(
                    text = time,
                    fontSize = 9.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                )
            }
        }
    }
}
