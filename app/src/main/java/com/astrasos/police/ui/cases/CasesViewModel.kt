package com.astrasos.police.ui.cases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrasos.police.data.model.Incident
import com.astrasos.police.data.repository.IncidentRepository
import com.astrasos.police.data.remote.SupabaseClientProvider
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CasesUiState(
    val categories: Map<String, List<Incident>> = emptyMap(),
    val selectedCategory: String = "",
    val severityFilter: String? = null,
    val isLoading: Boolean = true,
    val newIncidentEvent: Incident? = null
)

class CasesViewModel(private val repository: IncidentRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CasesUiState())
    val uiState: StateFlow<CasesUiState> = _uiState

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.getPoliceIncidents().collect { incidents ->
                val grouped = repository.groupByCategory(incidents)
                val firstCategory = grouped.keys.firstOrNull() ?: ""
                
                // Keep selected category if it still exists
                val currentSelected = _uiState.value.selectedCategory
                val nextCategory = if (grouped.containsKey(currentSelected)) currentSelected else firstCategory

                val previousIncidents = _uiState.value.categories["ALL"] ?: emptyList()
                var newIncident: Incident? = null
                
                if (previousIncidents.isNotEmpty() && incidents.size > previousIncidents.size) {
                    newIncident = incidents.firstOrNull { inc -> previousIncidents.none { it.id == inc.id } }
                }

                _uiState.value = _uiState.value.copy(
                    categories = grouped,
                    selectedCategory = nextCategory,
                    isLoading = false,
                    newIncidentEvent = newIncident ?: _uiState.value.newIncidentEvent
                )
            }
        }
    }

    fun clearNewIncidentEvent() {
        _uiState.value = _uiState.value.copy(newIncidentEvent = null)
    }

    fun selectCategory(type: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = type)
    }

    fun filterBySeverity(s: String?) {
        // Toggle if same
        val nextFilter = if (_uiState.value.severityFilter == s) null else s
        _uiState.value = _uiState.value.copy(severityFilter = nextFilter)
    }

    fun claimIncident(id: String) {
        viewModelScope.launch {
            val responderId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id ?: return@launch
            repository.claimIncident(id, responderId)
            // The Realtime subscription will automatically refresh the list
        }
    }
}
