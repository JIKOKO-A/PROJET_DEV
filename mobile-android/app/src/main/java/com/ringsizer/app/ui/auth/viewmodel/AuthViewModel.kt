package com.ringsizer.app.ui.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringsizer.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()
    
    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()
    
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthState.Loading
            authRepository.login(email, password)
                .onSuccess {
                    _loginState.value = AuthState.Success
                }
                .onFailure { exception ->
                    _loginState.value = AuthState.Error(exception.message ?: "Login failed")
                }
        }
    }
    
    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = AuthState.Loading
            authRepository.register(name, email, password)
                .onSuccess {
                    _registerState.value = AuthState.Success
                }
                .onFailure { exception ->
                    _registerState.value = AuthState.Error(exception.message ?: "Registration failed")
                }
        }
    }
    
    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()
    
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        object Success : AuthState()
        data class Error(val message: String) : AuthState()
    }
}

