package com.astrasos.police.ui.cases

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.ui.components.EmptyStateView
import com.astrasos.police.ui.theme.*
import com.astrasos.police.utils.NotificationUtils
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.pulltorefresh.PullToRefreshBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CasesScreen(
    viewModel: CasesViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToMap: (String) -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        NotificationUtils.createNotificationChannel(context)
    }

    LaunchedEffect(uiState.newIncidentEvent) {
        uiState.newIncidentEvent?.let { inc ->
            NotificationUtils.showIncidentNotification(context, inc)
            viewModel.clearNewIncidentEvent()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ACTIVE CASES",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* Drawer */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = SeverityCritical) { Text("2") } // Mock badge count
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = TextPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceElevated
                )
            )
        },
        containerColor = AppBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // New incident event banner
            AnimatedVisibility(
                visible = uiState.newIncidentEvent != null,
                enter = slideInVertically(animationSpec = spring())
            ) {
                uiState.newIncidentEvent?.let { inc ->
                    val cleanType = com.astrasos.police.data.repository.IncidentRepository.cleanThreatType(inc.threat_type)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .background(com.astrasos.police.ui.theme.SeverityCritical.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .border(2.dp, com.astrasos.police.ui.theme.SeverityCritical, RoundedCornerShape(4.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            "🔴  NEW CASE — $cleanType detected  [${inc.severity_score.uppercase()}]",
                            color = com.astrasos.police.ui.theme.SeverityCritical,
                            style = Typography.labelSmall,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                }
            }



            // Category Tabs
            if (uiState.categories.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = uiState.categories.keys.indexOf(uiState.selectedCategory).coerceAtLeast(0),
                    containerColor = AppBlack,
                    contentColor = ElectricBlue,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        val index = uiState.categories.keys.indexOf(uiState.selectedCategory).coerceAtLeast(0)
                        if (index < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[index]),
                                color = ElectricBlue
                            )
                        }
                    }
                ) {
                    uiState.categories.forEach { (category, incidents) ->
                        val isSelected = uiState.selectedCategory == category
                        Tab(
                            selected = isSelected,
                            onClick = { viewModel.selectCategory(category) },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = category,
                                        style = Typography.labelSmall,
                                        color = if (isSelected) TextPrimary else TextMuted
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(SurfaceElevated, RoundedCornerShape(50))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = incidents.size.toString(),
                                            style = Typography.labelSmall.copy(fontSize = 10.sp),
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Cases List
            val currentList = uiState.categories[uiState.selectedCategory] ?: emptyList()
            val filteredList = if (uiState.severityFilter != null) {
                currentList.filter { it.severity_score == uiState.severityFilter }
            } else {
                currentList
            }

            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                if (filteredList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            icon = Icons.Default.Security,
                            title = "No active cases",
                            subtitle = "All clear in your area"
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(filteredList, key = { it.id }) { incident ->
                            CaseCard(
                                incident = incident,
                                onClick = { onNavigateToDetail(incident.id) },
                                onClaim = {
                                    onNavigateToDetail(incident.id)
                                },
                                onMapView = { onNavigateToMap(incident.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
