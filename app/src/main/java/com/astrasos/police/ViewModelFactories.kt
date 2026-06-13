package com.astrasos.police

import android.content.Context
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.savedstate.SavedStateRegistryOwner
import com.astrasos.police.data.local.SessionManager
import com.astrasos.police.data.repository.IncidentRepository
import com.astrasos.police.ui.auth.AuthViewModel
import com.astrasos.police.ui.cases.CaseDetailViewModel
import com.astrasos.police.ui.cases.CasesViewModel
import com.astrasos.police.ui.map.RouteViewModel

class AuthViewModelFactory(private val sessionManager: SessionManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class CasesViewModelFactory(private val repository: IncidentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CasesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CasesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class CaseDetailViewModelFactory(
    private val incidentId: String,
    private val repository: IncidentRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CaseDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CaseDetailViewModel(incidentId, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class RouteViewModelFactory(
    private val incidentId: String,
    private val repository: IncidentRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RouteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RouteViewModel(incidentId, repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
