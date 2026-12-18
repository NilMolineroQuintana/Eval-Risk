package nil.eval.risk.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nil.eval.risk.AppError
import nil.eval.risk.domain.interfaces.AlertRepository
import nil.eval.risk.domain.interfaces.AuthRepository
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.UserConfig
import nil.eval.risk.service.TelemetryManager

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}



fun String.isValidEmail(): Boolean {
    val emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$".toRegex()
    return matches(emailRegex)
}

fun String.isValidPassword(): Boolean {
    return length >= 8
}

fun checks(email: String, password: String, isRegister: Boolean = false): AuthUiState.Error? {
    if (email.isEmpty() || password.isEmpty()) {
        return AuthUiState.Error(AppError.MissingFields.message)
    }

    if (!email.isValidEmail()) {
        return AuthUiState.Error(AppError.Auth.WrongFormatEmail.message)
    }

    if (isRegister && !password.isValidPassword()) {
        return AuthUiState.Error(AppError.Auth.WeakPassword.message)
    }
    return null
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val alertRepository: AlertRepository,
    private val telemetryManager: TelemetryManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun resetUiState() {
        _uiState.value = AuthUiState.Idle
    }

    fun registerUser(email: String, password: String) {

        val check = checks(email, password, true)
        if (check != null) {
            _uiState.value = check
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            val result = authRepository.registerUser(email, password)

            _uiState.value = if (result == AppError.Ok) {
                userRepository.clearLocalConfig()
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.message)
            }
        }
    }

    fun loginUser(email: String, password: String) {
        val check = checks(email, password)
        if (check != null) {
            _uiState.value = check
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            val result = authRepository.loginUser(email, password)

            _uiState.value = if (result == AppError.Ok) {
                userRepository.clearLocalConfig()
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.message)
            }
        }
    }

    fun resolveStartDestination(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val loggedIn = authRepository.isLoggedIn()
            val config = if (loggedIn) {
                val synced = userRepository.syncFromCloud()
                userRepository.getUserConfig().takeIf { synced || it.mode != null }
            } else null

            if (loggedIn && config == null) {
                logout()
                _uiState.value = AuthUiState.Error(AppError.User.LoadFailed.message)
            }

            val dest = when {
                config == null -> "login"
                config.mode == UserConfig.MODE_SENIOR -> when {
                    config.pin == null -> "pin/establish"
                    !telemetryManager.hasAllPermissions() -> "permissions"
                    else -> "mainsenior"
                }
                config.mode == UserConfig.MODE_CUIDADOR -> "alerts"
                else -> "mode"
            }
            onResult(dest)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.clearFcmFid()
            alertRepository.clear()
            userRepository.clearLocalConfig()
            authRepository.logout()
        }
    }

    fun recoverPassword(email: String) {
        if (!email.isValidEmail()) {
            _uiState.value = AuthUiState.Error(AppError.Auth.WrongFormatEmail.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            val result = authRepository.recoverPassword(email)

            _uiState.value = if (result == AppError.Ok) {
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.message)
            }
        }
    }
}