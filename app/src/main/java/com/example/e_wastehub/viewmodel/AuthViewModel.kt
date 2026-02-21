package com.example.e_wastehub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_wastehub.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data class Error(val msg: String) : AuthState()
    data object Success : AuthState()
}

class AuthViewModel : ViewModel() { private val repo: AuthRepository by lazy { AuthRepository() }


    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun register(name: String, email: String, password: String, role: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            val r = repo.register(name, email, password, role)
            _state.value = if (r.isSuccess) AuthState.Success
            else AuthState.Error(r.exceptionOrNull()?.message ?: "Error")
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            val r = repo.login(email, password)
            _state.value = if (r.isSuccess) AuthState.Success
            else AuthState.Error(r.exceptionOrNull()?.message ?: "Error")
        }
    }

    fun reset() { _state.value = AuthState.Idle }

    suspend fun getRole(): String = repo.getCurrentUserRole().getOrDefault("USER")
}
