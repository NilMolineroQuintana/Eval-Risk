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
import nil.eval.risk.domain.interfaces.AuthRepository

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

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun registerUser(email: String, password: String) {

        if (email.isEmpty() || password.isEmpty()) {
            _uiState.value = AuthUiState.Error(AppError.MissingFields.message)
            return
        }

        if (!email.isValidEmail()) {
            _uiState.value = AuthUiState.Error(AppError.Auth.WrongFormat.message)
            return
        }

        if (password.length < 8) {
            _uiState.value = AuthUiState.Error(AppError.Auth.WeakPassword.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            val result = authRepository.registerUser(email, password)

            _uiState.value = if (result == AppError.Ok) {
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.message)
            }
        }
    }

    fun loginUser(email: String, password: String) {
        if (!email.isValidEmail()) {
            _uiState.value = AuthUiState.Error(AppError.Auth.WrongFormat.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            val result = authRepository.loginUser(email, password)

            _uiState.value = if (result == AppError.Ok) {
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.message)
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun recoverPassword(email: String) {
        if (!email.isValidEmail()) {
            _uiState.value = AuthUiState.Error(AppError.Auth.WrongFormat.message)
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