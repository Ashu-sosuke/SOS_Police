package com.astrasos.police.data.repository

import com.astrasos.police.data.model.Incident
import com.astrasos.police.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class IncidentRepository {
    private val supabase = SupabaseClientProvider.client

    fun getPoliceIncidents(): Flow<List<Incident>> = flow {
        try {
            // Initial fetch via REST
            val incidents = supabase.postgrest["incidents"].select(columns = Columns.raw("*, users(full_name)")) {
                order("created_at", Order.DESCENDING)
            }.decodeList<Incident>()

            emit(incidents)

            // Try Realtime — not all environments/emulators support WebSocket
            try {
                val channel = supabase.realtime.channel("public:incidents")
                val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "incidents"
                }
                channel.subscribe()

                // Map realtime changes to a re-fetch
                emitAll(changes.map {
                    supabase.postgrest["incidents"].select(columns = Columns.raw("*, users(full_name)")) {
                        order("created_at", Order.DESCENDING)
                    }.decodeList<Incident>()
                })
            } catch (e: Exception) {
                android.util.Log.w("IncidentRepo", "Realtime not available, polling only: ${e.message}")
                // No realtime — just keep the initial snapshot
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getIncidentById(id: String): Incident? {
        return try {
            supabase.postgrest["incidents"].select(columns = Columns.raw("*, users(full_name)")) {
                filter { eq("id", id) }
            }.decodeSingleOrNull<Incident>()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun observeIncident(id: String): Flow<Incident?> = flow {
        try {
            val initial = getIncidentById(id)
            emit(initial)

            // Try to set up realtime. If WebSocket is not supported, just keep the initial value.
            try {
                val channel = supabase.realtime.channel("public:incidents:id=$id")
                val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "incidents"
                    filter = "id=eq.$id"
                }
                channel.subscribe()
                emitAll(changes.map { getIncidentById(id) })
            } catch (e: Exception) {
                // WebSocket not supported or failed — keep initial value, no crash
                android.util.Log.w("IncidentRepo", "Realtime unavailable, using REST only: ${e.message}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun claimIncident(incidentId: String, responderId: String): Boolean {
        return try {
            supabase.postgrest["incidents"].update(
                {
                    set("status", "RESPONDING")
                }
            ) {
                filter { eq("id", incidentId) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun releaseIncident(incidentId: String): Boolean {
        return try {
            supabase.postgrest["incidents"].update(
                { set("status", "PENDING") }
            ) {
                filter { eq("id", incidentId) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun resolveIncident(incidentId: String, notes: String): Boolean {
        return try {
            supabase.postgrest["incidents"].update(
                {
                    set("status", "RESOLVED")
                }
            ) {
                filter { eq("id", incidentId) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun groupByCategory(incidents: List<Incident>): Map<String, List<Incident>> {
        val map = LinkedHashMap<String, List<Incident>>()
        
        val sortedIncidents = incidents.sortedByDescending { it.created_at }

        val active = sortedIncidents.filter {
            it.status.equals("active", ignoreCase = true) ||
            it.status.equals("pending", ignoreCase = true) ||
            it.status.equals("responding", ignoreCase = true) ||
            it.status.equals("analyzed", ignoreCase = true)
        }

        // RECENT = only the 5 most recent active/responding incidents
        map["RECENT"] = active.take(5)

        map["SOLVED"] = sortedIncidents.filter {
            it.status.equals("resolved", ignoreCase = true) ||
            it.status.equals("safe", ignoreCase = true)
        }

        map["FALSE"] = sortedIncidents.filter {
            it.status.equals("false_alarm", ignoreCase = true) ||
            it.threat_type?.contains("FALSE_ALARM", ignoreCase = true) == true
        }

        map["ALL"] = sortedIncidents

        return map
    }

    companion object {
        /** Strips the AI confidence suffix e.g. "FIRE (Conf: 98.0%)" → "FIRE" */
        fun cleanThreatType(raw: String?): String {
            if (raw == null) return "UNKNOWN"
            val idx = raw.indexOf(" (Conf")
            return if (idx >= 0) raw.substring(0, idx).trim() else raw.trim()
        }
    }

    fun observeLiveLocation(incidentId: String): Flow<com.astrasos.police.data.model.LiveLocation?> = flow {
        try {
            // Initial fetch
            val initial = supabase.postgrest["live_locations"].select {
                filter { eq("incident_id", incidentId) }
            }.decodeSingleOrNull<com.astrasos.police.data.model.LiveLocation>()

            emit(initial)

            // Try realtime — catch WebSocket failures gracefully
            try {
                val channel = supabase.realtime.channel("public:live_locations:incident_id=$incidentId")
                val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "live_locations"
                    filter = "incident_id=eq.$incidentId"
                }
                channel.subscribe()
                emitAll(changes.map {
                    supabase.postgrest["live_locations"].select {
                        filter { eq("incident_id", incidentId) }
                    }.decodeSingleOrNull<com.astrasos.police.data.model.LiveLocation>()
                })
            } catch (e: Exception) {
                android.util.Log.w("IncidentRepo", "LiveLocation realtime unavailable: ${e.message}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
