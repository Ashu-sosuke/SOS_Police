package com.astrasos.police.ui.cases

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrasos.police.data.model.Incident
import com.astrasos.police.data.remote.SupabaseClientProvider
import com.astrasos.police.data.repository.IncidentRepository
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flow
import android.util.Log

class CaseDetailViewModel(
    private val incidentId: String,
    private val repository: IncidentRepository
) : ViewModel() {

    private val _incident = MutableStateFlow<Incident?>(null)
    val incident: StateFlow<Incident?> = _incident

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        if (incidentId.isNotEmpty()) {
            viewModelScope.launch {
                // Try realtime first; fall back to a single REST fetch if WebSocket fails
                try {
                    repository.observeIncident(incidentId).collect {
                        _incident.value = it
                        _isLoading.value = false
                    }
                } catch (e: Exception) {
                    Log.e("CaseDetailVM", "Realtime failed, falling back to REST: $e")
                    // Fallback: single fetch
                    try {
                        _incident.value = repository.getIncidentById(incidentId)
                    } catch (e2: Exception) {
                        Log.e("CaseDetailVM", "REST fetch also failed: $e2")
                    }
                    _isLoading.value = false
                }
            }
        } else {
            Log.e("CaseDetailVM", "incidentId is empty — SavedStateHandle not ready")
            _isLoading.value = false
        }
    }

    fun claimCase() {
        viewModelScope.launch {
            val responderId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: return@launch
            repository.claimIncident(incidentId, responderId)
        }
    }

    fun releaseCase() {
        viewModelScope.launch {
            // Reset status back to PENDING
            try {
                repository.releaseIncident(incidentId)
            } catch (e: Exception) {
                Log.e("CaseDetailVM", "Release failed: $e")
            }
        }
    }

    fun resolveCase(notes: String) {
        viewModelScope.launch {
            repository.resolveIncident(incidentId, notes)
        }
    }
}
