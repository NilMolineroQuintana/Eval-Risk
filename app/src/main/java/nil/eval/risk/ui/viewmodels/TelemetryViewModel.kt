package nil.eval.risk.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nil.eval.risk.AppError
import nil.eval.risk.data.repository.NetworkMonitor
import nil.eval.risk.domain.interfaces.TelemetryRepository
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.service.TelemetryManager

sealed interface TelemetryUiState {
    object Idle : TelemetryUiState
    data class Error(val message: String) : TelemetryUiState
}

@HiltViewModel
class TelemetryViewModel @Inject constructor(
    private val telemetryManager: TelemetryManager,
    private val telemetryRepository: TelemetryRepository,
    private val userRepository: UserRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<TelemetryUiState>(TelemetryUiState.Idle)
    val uiState: StateFlow<TelemetryUiState> = _uiState.asStateFlow()

    val isConnected: StateFlow<Boolean> = combine(telemetryManager.isRunning, networkMonitor.isOnline) { running, online ->
        running && online
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val latestSnapshot: StateFlow<ContextSnapshot?> = telemetryRepository.observeLatest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun resetUiState() {
        _uiState.value = TelemetryUiState.Idle
    }

    fun start() {
        val result = telemetryManager.start()
        if (result != AppError.Ok) {
            _uiState.value = TelemetryUiState.Error(result.message)
            return
        }
        viewModelScope.launch { userRepository.saveDeviceInfo() }
    }

    fun hasLocationPermission() = telemetryManager.hasLocationPermission()
    fun hasBackgroundLocationPermission() = telemetryManager.hasBackgroundLocationPermission()
    fun hasNotificationPermission() = telemetryManager.hasNotificationPermission()
    fun hasAllPermissions() = telemetryManager.hasAllPermissions()
}
