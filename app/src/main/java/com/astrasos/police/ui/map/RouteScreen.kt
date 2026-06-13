package com.astrasos.police.ui.map

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrasos.police.ui.components.AstraButton
import com.astrasos.police.ui.components.ButtonVariant
import com.astrasos.police.ui.components.PulsingDot
import com.astrasos.police.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

val DarkMapStyle = """
[
  {
    "elementType": "geometry",
    "stylers": [
      {
        "color": "#0A0C14"
      }
    ]
  },
  {
    "elementType": "labels.text.fill",
    "stylers": [
      {
        "color": "#94A3B8"
      }
    ]
  },
  {
    "elementType": "labels.text.stroke",
    "stylers": [
      {
        "color": "#111827"
      }
    ]
  },
  {
    "featureType": "administrative.locality",
    "elementType": "labels.text.fill",
    "stylers": [
      {
        "color": "#E2E8F0"
      }
    ]
  },
  {
    "featureType": "poi.park",
    "elementType": "geometry",
    "stylers": [
      {
        "color": "#111827"
      }
    ]
  },
  {
    "featureType": "road",
    "elementType": "geometry",
    "stylers": [
      {
        "color": "#1E2130"
      }
    ]
  },
  {
    "featureType": "water",
    "elementType": "geometry",
    "stylers": [
      {
        "color": "#172033"
      }
    ]
  }
]
"""

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun RouteScreen(
    viewModel: RouteViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val locationPermissionState = rememberPermissionState(android.Manifest.permission.ACCESS_FINE_LOCATION)

    val incident by viewModel.incident.collectAsState()
    val victimLocation by viewModel.victimLocation.collectAsState()
    val officerLocation by viewModel.officerLocation.collectAsState()
    val routePolyline by viewModel.routePolyline.collectAsState()
    val routeInfo by viewModel.routeInfo.collectAsState()
    val isCalculating by viewModel.isCalculating.collectAsState()

    LaunchedEffect(locationPermissionState.status) {
        if (locationPermissionState.status.isGranted) {
            viewModel.startLocationUpdates()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NAVIGATE TO INCIDENT", style = Typography.titleMedium, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.recalculateRoute() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recalculate", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBlack)
            )
        },
        containerColor = AppBlack
    ) { padding ->
        if (!locationPermissionState.status.isGranted) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Location permission is required for routing.", color = TextPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    AstraButton(text = "Grant Permission", onClick = { locationPermissionState.launchPermissionRequest() })
                }
            }
            return@Scaffold
        }

        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(victimLocation ?: LatLng(0.0, 0.0), 15f)
            }

            LaunchedEffect(victimLocation, officerLocation) {
                if (victimLocation != null && officerLocation != null) {
                    val bounds = LatLngBounds.builder()
                        .include(victimLocation!!)
                        .include(officerLocation!!)
                        .build()
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 150))
                } else if (victimLocation != null) {
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(victimLocation!!, 15f))
                }
            }

            GoogleMap(
                modifier = Modifier.fillMaxSize().padding(bottom = 260.dp),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    mapStyleOptions = MapStyleOptions(DarkMapStyle),
                    isMyLocationEnabled = locationPermissionState.status.isGranted
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    compassEnabled = true,
                    myLocationButtonEnabled = locationPermissionState.status.isGranted
                )
            ) {
                // Victim marker (red)
                if (victimLocation != null) {
                    Marker(
                        state = MarkerState(position = victimLocation!!),
                        title = "Victim - Live Location",
                        snippet = "${victimLocation!!.latitude}, ${victimLocation!!.longitude}",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    )
                    // Pulsing circle around victim
                    Circle(
                        center = victimLocation!!,
                        radius = 50.0,
                        fillColor = Color(0x30FF3366),
                        strokeColor = Color(0x80FF3366),
                        strokeWidth = 2f
                    )
                }

                // Officer marker (blue)
                if (officerLocation != null) {
                    Marker(
                        state = MarkerState(position = officerLocation!!),
                        title = "You (Officer)",
                        snippet = "${officerLocation!!.latitude}, ${officerLocation!!.longitude}",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }

                // Route polyline
                if (routePolyline.isNotEmpty()) {
                    Polyline(
                        points = routePolyline,
                        color = ElectricBlue,
                        width = 14f,
                        geodesic = true
                    )
                }
            }

            // Bottom Info Panel
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                color = SurfaceElevated,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "🔴 ${incident?.threat_type} · ${incident?.severity_score}",
                        style = Typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = DividerColor)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (isCalculating) {
                        Text("Calculating route...", style = Typography.bodyMedium, color = TextMuted)
                    } else if (routeInfo != null) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("📏 ${routeInfo!!.distanceText}", style = Typography.bodyMedium, color = TextPrimary)
                            Text("⏱ ETA: ${routeInfo!!.durationText}", style = Typography.bodyMedium, color = TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("🛣 Via: ${routeInfo!!.viaStreet}", style = Typography.bodyMedium, color = TextSecondary)
                    } else if (routePolyline.isNotEmpty()) {
                        Text("Driving route unavailable across ocean. Showing direct line.", style = Typography.bodyMedium, color = TextMuted)
                    } else {
                        Text("Waiting for locations...", style = Typography.bodyMedium, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live tracking indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingDot(color = SeverityCritical, size = 8.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("VICTIM", style = Typography.labelSmall, color = TextMuted)
                                Text(
                                    text = if (victimLocation != null)
                                        "${String.format("%.5f", victimLocation!!.latitude)}, ${String.format("%.5f", victimLocation!!.longitude)}"
                                    else "Waiting...",
                                    style = Typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingDot(color = ElectricBlue, size = 8.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("YOU", style = Typography.labelSmall, color = TextMuted)
                                Text(
                                    text = if (officerLocation != null)
                                        "${String.format("%.5f", officerLocation!!.latitude)}, ${String.format("%.5f", officerLocation!!.longitude)}"
                                    else "GPS loading...",
                                    style = Typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AstraButton(
                        text = "OPEN IN GOOGLE MAPS",
                        onClick = {
                            victimLocation?.let { loc ->
                                val uri = Uri.parse("google.navigation:q=${loc.latitude},${loc.longitude}")
                                val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                mapIntent.setPackage("com.google.android.apps.maps")
                                context.startActivity(mapIntent)
                            }
                        },
                        variant = ButtonVariant.PRIMARY
                    )
                }
            }
        }
    }
}
