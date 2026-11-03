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
import nil.eval.risk.domain.interfaces.UserRepository

sealed interface UserUiState {
    object Idle : UserUiState
    object Loading : UserUiState
    object Success : UserUiState
    data class Error(val message: String) : UserUiState
}

fun String.isValidPin(): Boolean {
    return length in 4..6 && all { it.isDigit() }
}

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Idle)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    fun resetUiState() {
        _uiState.value = UserUiState.Idle
    }

    fun saveMode(mode: String) {
        if (_uiState.value is UserUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = UserUiState.Loading

            val result = userRepository.saveMode(mode)

            _uiState.value = if (result == AppError.Ok) {
                UserUiState.Success
            } else {
                UserUiState.Error(result.message)
            }
        }
    }

    fun savePin(pin: String) {
        if (!pin.isValidPin()) {
            _uiState.value = UserUiState.Error(AppError.User.InvalidPin.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = UserUiState.Loading

            val result = userRepository.savePin(pin)

            _uiState.value = if (result == AppError.Ok) {
                UserUiState.Success
            } else {
                UserUiState.Error(result.message)
            }
        }
    }

    fun checkPin(pin: String) {
        if (pin.isEmpty()) {
            _uiState.value = UserUiState.Error(AppError.MissingFields.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = UserUiState.Loading

            val config = userRepository.getUserConfig()

            _uiState.value = when {
                config == null -> UserUiState.Error(AppError.User.LoadFailed.message)
                config.pin == pin -> UserUiState.Success
                else -> UserUiState.Error(AppError.User.WrongPin.message)
            }
        }
    }
}
