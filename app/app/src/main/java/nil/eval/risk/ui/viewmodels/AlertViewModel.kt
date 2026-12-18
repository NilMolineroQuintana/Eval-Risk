package nil.eval.risk.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nil.eval.risk.domain.interfaces.AlertRepository
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.SeniorAlert
import nil.eval.risk.service.TelemetryManager

@HiltViewModel
class AlertViewModel @Inject constructor(
    private val alertRepository: AlertRepository,
    private val userRepository: UserRepository,
    private val telemetryManager: TelemetryManager
) : ViewModel() {

    val alerts: StateFlow<List<SeniorAlert>> = alertRepository.observeAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch { userRepository.saveFcmFid() }
    }

    fun hasNotificationPermission() = telemetryManager.hasNotificationPermission()

    fun clear() {
        viewModelScope.launch { alertRepository.clear() }
    }
}
