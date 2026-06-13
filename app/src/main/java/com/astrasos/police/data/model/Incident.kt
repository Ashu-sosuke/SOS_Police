package com.astrasos.police.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Incident(
    val id: String,
    val user_id: String? = null,
    val status: String = "PENDING",                    // "PENDING" | "RESPONDING" | "RESOLVED"
    val threat_type: String? = null,
    val secondary_threats: List<String> = emptyList(),
    @SerialName("final_severity") val severity_score: String = "LOW",
    val services_needed: List<String> = emptyList(),
    @SerialName("summary") val threat_summary: String? = null,
    val victim_count: Int = 0,
    val stress_score: Double? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val transcript: String? = null,
    val audio_url: String? = null,
    val is_emergency: Boolean? = null,
    val intent: String? = null,
    val confidence: Double? = null,
    val recommended_action: String? = null,
    val situation_details: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val users: IncidentUser? = null
)

@Serializable
data class IncidentUser(
    val full_name: String? = null
)

data class IncidentCategory(
    val name: String,
    val threatType: String,
    val incidents: List<Incident>
)

enum class CaseStatus { 
    ACTIVE, RESPONDING, RESOLVED, FALSE_ALARM 
}
