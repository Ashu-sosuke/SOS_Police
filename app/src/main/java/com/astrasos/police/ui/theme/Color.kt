package com.astrasos.police.ui.theme

import androidx.compose.ui.graphics.Color

val AppBackground = Color(0xFFF8FAFC) // Slate 50 (Very light gray)
val AppBlack = Color(0xFFFFFFFF)      // Pure White for main content
val SurfaceDark = Color(0xFFFFFFFF)   // Pure White for cards/components
val SurfaceElevated = Color(0xFFF1F5F9) // Slate 100 (Secondary surfaces/topbars)

// Brand / Accents
val ElectricBlue = Color(0xFF2563EB) // Vivid Blue
val BlueLight = Color(0xFF3B82F6)
val BlueMuted = Color(0xFF1D4ED8)

// Text Colors
val TextPrimary = Color(0xFF0F172A)   // Slate 900
val TextSecondary = Color(0xFF475569) // Slate 600
val TextMuted = Color(0xFF94A3B8)     // Slate 400

// Structural
val DividerColor = Color(0xFFE2E8F0)
val SurfaceColor = Color(0xFFFFFFFF)
val InputBorder = Color(0xFFCBD5E1)

// Incident Severity / Status
val SeverityCritical = Color(0xFFEF4444) // Red
val SeverityHigh = Color(0xFFF97316)     // Orange
val SeverityMedium = Color(0xFFEAB308)   // Yellow
val SeverityLow = Color(0xFF22C55E)      // Green

// Specific Threat Colors
val ThreatAssault = SeverityCritical
val ThreatKidnap = SeverityCritical
val ThreatFire = SeverityCritical
val ThreatMedical = SeverityHigh
val ThreatAccident = SeverityHigh
val ThreatPanic = SeverityHigh
val ThreatFalseAlarm = TextMuted

// Extra semantic colors if needed
val PrimaryBlue = Color(0xFF3B82F6)
val PrimaryRed = Color(0xFFEF4444)
val PrimaryYellow = Color(0xFFEAB308)
val PrimaryGreen = Color(0xFF22C55E)
val PrimaryPurple = Color(0xFFA855F7)
val PrimaryOrange = Color(0xFFF97316)
