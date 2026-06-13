package com.astrasos.police.ui.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.astrasos.police.BuildConfig
import com.astrasos.police.data.repository.IncidentRepository
import com.astrasos.police.ui.components.*
import com.astrasos.police.ui.theme.*
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(
    viewModel: CaseDetailViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToMap: (String) -> Unit
) {
    val incident by viewModel.incident.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showResolveSheet by remember { mutableStateOf(false) }
    var showChatSheet by remember { mutableStateOf(false) }

    if (isLoading || incident == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryBlue)
        }
        return
    }

    val inc = incident!!
    val cleanType = IncidentRepository.cleanThreatType(inc.threat_type)
    val threatColor = SeverityUtils.threatColor(cleanType)
    val severityColor = SeverityUtils.severityColor(inc.severity_score)

    val hasCoords = (inc.latitude != null && inc.longitude != null &&
            inc.latitude != 0.0 && inc.longitude != 0.0)
    val mapUrl = if (hasCoords) {
        "https://maps.googleapis.com/maps/api/staticmap" +
                "?center=${inc.latitude},${inc.longitude}" +
                "&zoom=15&size=600x220&markers=color:red%7C${inc.latitude},${inc.longitude}" +
                "&key=${BuildConfig.GOOGLE_MAPS_KEY}"
    } else null

    val stressVal = inc.stress_score
    val stressPct = if (stressVal != null) (stressVal * 100).toInt() else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "CASE DETAILS",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = {
            Surface(
                color = AppBackground,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isClaimed = inc.status.equals("RESPONDING", ignoreCase = true) ||
                            inc.status.equals("RESOLVED", ignoreCase = true)
                    AstraButton(
                        text = if (isClaimed) "RELEASE CASE" else "CLAIM CASE",
                        onClick = { if (isClaimed) viewModel.releaseCase() else viewModel.claimCase() },
                        variant = ButtonVariant.PRIMARY,
                        modifier = Modifier.weight(1f)
                    )
                    AstraButton(
                        text = "RESOLVED ✓",
                        onClick = { showResolveSheet = true },
                        variant = ButtonVariant.OUTLINED,
                        modifier = Modifier.weight(1f)
                    )
                    AstraButton(
                        text = "SILENT CHAT",
                        onClick = { showChatSheet = true },
                        variant = ButtonVariant.OUTLINED,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        containerColor = AppBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // ── Hero map / header ─────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    if (mapUrl != null) {
                        AsyncImage(
                            model = mapUrl,
                            contentDescription = "Map Thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SurfaceDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.LocationOff, null, tint = TextMuted, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No GPS data", color = TextMuted, fontSize = 13.sp)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IncidentStatusChip(status = inc.status)
                            Box(
                                modifier = Modifier
                                    .background(severityColor, RoundedCornerShape(4.dp))
                                    .border(2.dp, DividerColor, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = inc.severity_score.uppercase(),
                                    fontFamily = SpaceGrotesk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        Column {
                            Text(
                                text = if (cleanType == "UNKNOWN") "ANALYZING" else cleanType,
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                color = Color.White
                            )
                            if (inc.intent != null && inc.intent != "general") {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Intent: ${inc.intent}",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }
            }

            // ── Case ID & timestamp ───────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .background(SurfaceColor, RoundedCornerShape(4.dp))
                        .border(2.dp, DividerColor, RoundedCornerShape(4.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CASE ID", style = Typography.labelSmall, color = TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "#INC-${inc.id.take(8).uppercase()}",
                            fontFamily = JetBrainsMono,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("REPORTED AT", style = Typography.labelSmall, color = TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = inc.created_at?.take(19)?.replace("T", " ") ?: "Unknown",
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            // ── 4-stat grid ───────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BigStatCard(
                            label = "SEVERITY",
                            value = inc.severity_score.uppercase(),
                            valueColor = severityColor,
                            icon = Icons.Default.Warning,
                            modifier = Modifier.weight(1f)
                        )
                        BigStatCard(
                            label = "VICTIMS",
                            value = inc.victim_count.toString(),
                            valueColor = if (inc.victim_count > 0) ElectricBlue else TextMuted,
                            icon = Icons.Default.Person,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BigStatCard(
                            label = "STRESS",
                            value = if (stressPct != null) "$stressPct%" else "—",
                            valueColor = when {
                                stressPct == null -> TextMuted
                                stressPct > 80 -> ElectricBlue
                                stressPct > 50 -> PrimaryOrange
                                else -> PrimaryGreen
                            },
                            icon = Icons.Default.Favorite,
                            modifier = Modifier.weight(1f)
                        )
                        BigStatCard(
                            label = "CONFIDENCE",
                            value = inc.confidence?.let { "${(it * 100).toInt()}%" } ?: "—",
                            valueColor = TextPrimary,
                            icon = Icons.Default.Shield,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ── Recommended action (if available) ─────────────────────
            if (inc.is_emergency == true) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .background(ElectricBlue.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .border(2.dp, ElectricBlue, RoundedCornerShape(4.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Emergency, null, tint = ElectricBlue, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "⚠ EMERGENCY DECLARED — Immediate response required",
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = ElectricBlue
                            )
                        }
                    }
                }
            }

            // ── AI Summary ───────────────────────────────────────────
            item {
                DetailSection(title = "AI SUMMARY") {
                    Text(
                        text = inc.threat_summary ?: "Analysis in progress or no summary available.",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 21.sp
                    )
                }
            }

            // ── Situation details (if available) ─────────────────────
            if (!inc.situation_details.isNullOrBlank()) {
                item {
                    DetailSection(title = "SITUATION DETAILS") {
                        Text(
                            text = inc.situation_details,
                            fontSize = 14.sp,
                            color = TextSecondary,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            // ── Audio Transcript ─────────────────────────────────────
            item {
                DetailSection(title = "AUDIO TRANSCRIPT") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppBackground, RoundedCornerShape(4.dp))
                            .border(1.5.dp, DividerColor, RoundedCornerShape(4.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = inc.transcript ?: "No transcript available.",
                            fontFamily = JetBrainsMono,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // ── Responding services + secondary threats ───────────────
            item {
                DetailSection(title = "RESPONDING SERVICES") {
                    if (inc.services_needed.isEmpty()) {
                        Text("No specific services flagged.", fontSize = 13.sp, color = TextMuted)
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            inc.services_needed.forEach { service ->
                                val svcColor = when (service.uppercase()) {
                                    "POLICE" -> PrimaryBlue
                                    "AMBULANCE", "MEDICAL" -> ElectricBlue
                                    "FIRE" -> PrimaryOrange
                                    else -> TextMuted
                                }
                                ServiceTag(label = service, color = svcColor)
                            }
                        }
                    }

                    if (inc.secondary_threats.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Secondary threats:", fontSize = 12.sp, color = TextMuted)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            inc.secondary_threats.forEach { threat ->
                                ServiceTag(label = threat, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // ── Location ─────────────────────────────────────────────
            item {
                DetailSection(title = "LAST KNOWN LOCATION") {
                    if (hasCoords) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "%.6f, %.6f".format(inc.latitude, inc.longitude),
                                fontFamily = JetBrainsMono,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        AstraButton(
                            text = "📍  NAVIGATE TO VICTIM",
                            onClick = { onNavigateToMap(inc.id) },
                            variant = ButtonVariant.PRIMARY
                        )
                    } else {
                        Text("GPS coordinates not available.", fontSize = 13.sp, color = TextMuted)
                    }
                }
            }

            // ── Incident timeline ─────────────────────────────────────
            item {
                DetailSection(title = "INCIDENT TIMELINE") {
                    TimelineItem(
                        time = inc.created_at?.take(19)?.replace("T", " ") ?: "Unknown",
                        content = "Incident reported"
                    )
                    TimelineItem(
                        time = "Auto",
                        content = "AI analysis ${if (inc.threat_type != null) "completed" else "queued"}"
                    )
                    if (inc.status.equals("RESPONDING", ignoreCase = true)) {
                        TimelineItem(
                            time = inc.updated_at?.take(19)?.replace("T", " ") ?: "Unknown",
                            content = "Officer assigned — responding"
                        )
                    }
                    TimelineItem(
                        time = if (inc.status.equals("RESOLVED", ignoreCase = true))
                            inc.updated_at?.take(19)?.replace("T", " ") ?: "Unknown"
                        else "Now",
                        content = if (inc.status.equals("RESOLVED", ignoreCase = true))
                            "Incident resolved ✓"
                        else
                            "Pending resolution",
                        isLast = true
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showResolveSheet) {
        ConfirmBottomSheet(
            title = "Mark as Resolved",
            message = "Are you sure you want to mark this incident as resolved?",
            confirmText = "Resolve Incident",
            showNotesField = true,
            onConfirm = { notes ->
                viewModel.resolveCase(notes)
                showResolveSheet = false
                onNavigateBack()
            },
            onDismiss = { showResolveSheet = false }
        )
    }

    if (showChatSheet) {
        val chatViewModel: OfficerChatViewModel = viewModel()
        OfficerChatSheet(
            incidentId = inc.id,
            viewModel = chatViewModel,
            onDismiss = { showChatSheet = false }
        )
    }
}

// ── Shared helpers ────────────────────────────────────────────────────────────

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = TextMuted,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.width(8.dp))
            Divider(
                modifier = Modifier.weight(1f),
                color = DividerColor,
                thickness = 1.dp
            )
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun BigStatCard(
    label: String,
    value: String,
    valueColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(SurfaceColor, RoundedCornerShape(4.dp))
            .border(2.dp, DividerColor, RoundedCornerShape(4.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = valueColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text(label, style = Typography.labelSmall, color = TextMuted)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = valueColor
            )
        }
    }
}

@Composable
private fun ServiceTag(label: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .border(1.5.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = color
        )
    }
}
