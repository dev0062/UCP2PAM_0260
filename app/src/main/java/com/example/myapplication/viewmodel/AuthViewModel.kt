package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.AuthRequest
import com.example.myapplication.repository.TernakRepository
import com.example.myapplication.utils.SessionManager
import kotlinx.coroutines.launch
import kotlin.fold

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: TernakRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isLoginSuccess = false)
            val result = repository.login(AuthRequest(email = email.trim(), password = password))
            result.fold(
                onSuccess = { response ->
                    val token = response.token
                    if (!token.isNullOrEmpty()) {
                        sessionManager.saveToken(token)
                        uiState = uiState.copy(isLoading = false, isLoginSuccess = true)
                    } else {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = "Token JWT tidak ditemukan pada response server."
                        )
                    }
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal melakukan login."
                    )
                }
            )
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, isRegisterSuccess = false)
            val result = repository.register(
                AuthRequest(username = username.trim(), email = email.trim(), password = password)
            )
            result.fold(
                onSuccess = {
                    uiState = uiState.copy(isLoading = false, isRegisterSuccess = true)
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mendaftarkan akun."
                    )
                }
            )
        }
    }

    fun logout() {
        sessionManager.clearSession()
        uiState = AuthUiState()
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun resetRegisterState() {
        uiState = uiState.copy(isRegisterSuccess = false)
    }
}