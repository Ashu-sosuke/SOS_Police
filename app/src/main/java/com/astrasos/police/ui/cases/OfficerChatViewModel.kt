package com.astrasos.police.ui.cases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrasos.police.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
    val id: String = "",
    val incident_id: String,
    val sender_type: String,
    val message_text: String? = null,
    val quick_action: String? = null,
    val action_code: String? = null,
    val sent_at: String = "",
    val is_read: Boolean = false,
    val sender_name: String? = null
)

class OfficerChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private var channel: RealtimeChannel? = null

    fun loadChat(incidentId: String) {
        viewModelScope.launch {
            try {
                // Fetch initial
                val initial = SupabaseClientProvider.client.postgrest["incident_messages"]
                    .select {
                        filter { eq("incident_id", incidentId) }
                    }
                    .decodeList<ChatMessage>()
                    .sortedBy { it.sent_at }
                _messages.value = initial

                // Subscribe to Realtime
                channel = SupabaseClientProvider.client.realtime.channel("chat_officer:$incidentId")
                
                val flow = channel?.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "incident_messages"
                    filter = "incident_id=eq.$incidentId"
                }

                channel?.subscribe()

                flow?.collect { change ->
                    val msgs = SupabaseClientProvider.client.postgrest["incident_messages"]
                        .select {
                            filter { eq("incident_id", incidentId) }
                        }
                        .decodeList<ChatMessage>()
                        .sortedBy { it.sent_at }
                    _messages.value = msgs
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sendQuickReply(incidentId: String, replyText: String) {
        viewModelScope.launch {
            try {
                val msg = ChatMessage(
                    incident_id = incidentId,
                    sender_type = "officer",
                    message_text = replyText,
                    sender_name = "Responding Officer"
                )
                SupabaseClientProvider.client.postgrest["incident_messages"].insert(msg)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            channel?.let { SupabaseClientProvider.client.realtime.removeChannel(it) }
        }
    }
}
