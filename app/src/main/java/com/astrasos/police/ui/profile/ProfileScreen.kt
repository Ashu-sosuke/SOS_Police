package com.astrasos.police.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.data.remote.SupabaseClientProvider
import com.astrasos.police.ui.components.AstraButton
import com.astrasos.police.ui.components.ButtonVariant
import com.astrasos.police.ui.theme.*
import io.github.jan.supabase.gotrue.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit
) {
    val supabase = SupabaseClientProvider.client
    val user = supabase.auth.currentUserOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OFFICER PROFILE", style = Typography.titleMedium, color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBlack)
            )
        },
        containerColor = AppBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(SurfaceElevated, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = ElectricBlue,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = user?.email ?: "Unknown Officer",
                style = Typography.titleMedium.copy(fontSize = 20.sp),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ID: ${user?.id?.take(8)}...",
                style = Typography.bodyMedium,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text("STATUS", style = Typography.labelSmall, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(SeverityLow, CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Available for dispatch", style = Typography.bodyMedium, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            AstraButton(
                text = "SIGN OUT",
                onClick = onLogout,
                variant = ButtonVariant.OUTLINED,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
