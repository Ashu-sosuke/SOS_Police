package com.astrasos.police.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LiveLocation(
    val id: String? = null,
    val incident_id: String,
    val latitude: Double,
    val longitude: Double,
    val updated_at: String? = null
)
