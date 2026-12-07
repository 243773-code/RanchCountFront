package com.zeba.rancho.core.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ConnectionStatus { Checking, Connected, Disconnected }

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val passwordError: String? = null,
    val rememberMe: Boolean = true,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.Checking,
    val connectionDetail: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkServerConnection()
    }

    fun checkServerConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(connectionStatus = ConnectionStatus.Checking, connectionDetail = null) }
            when (val res = authRepository.checkConnection()) {
                is Resource.Success -> _uiState.update {
                    it.copy(connectionStatus = ConnectionStatus.Connected, connectionDetail = null)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(connectionStatus = ConnectionStatus.Disconnected, connectionDetail = res.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onUsernameChange(value: String) =
        _uiState.update { it.copy(username = value, usernameError = null, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    fun onRememberChange(value: Boolean) = _uiState.update { it.copy(rememberMe = value) }

    fun togglePasswordVisibility() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        // Mismas reglas que valida el backend (LoginRequest): usuario 3-60, contraseña 6-100.
        val userError = when {
            current.username.isBlank() -> "El nombre de usuario es obligatorio"
            current.username.trim().length < 3 -> "Mínimo 3 caracteres"
            current.username.trim().length > 60 -> "Máximo 60 caracteres"
            else -> null
        }
        val passError = when {
            current.password.isBlank() -> "La contraseña es obligatoria"
            current.password.length < 6 -> "Mínimo 6 caracteres"
            current.password.length > 100 -> "Máximo 100 caracteres"
            else -> null
        }
        if (userError != null || passError != null) {
            _uiState.update { it.copy(usernameError = userError, passwordError = passError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.login(current.username, current.password, current.rememberMe)) {
                Resource.Loading -> Unit
                // La sesión llega por authRepository.session y la app cambia de pantalla sola.
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        password = "",
                        connectionStatus = ConnectionStatus.Connected,
                        connectionDetail = null
                    )
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }
}
