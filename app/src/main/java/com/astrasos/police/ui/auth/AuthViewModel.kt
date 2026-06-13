package com.astrasos.police.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrasos.police.data.local.SessionManager
import com.astrasos.police.data.remote.SupabaseClientProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.user.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: UserInfo) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val sessionManager: SessionManager) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    private val supabase = SupabaseClientProvider.client

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                supabase.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                
                val user = supabase.auth.currentUserOrNull()
                if (user != null) {
                    val token = supabase.auth.currentAccessTokenOrNull()
                    if (token != null) {
                        sessionManager.saveToken(token)
                    }
                    _uiState.value = AuthUiState.Success(user)
                } else {
                    _uiState.value = AuthUiState.Error("User not found after login.")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = AuthUiState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
