package nil.eval.risk.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import nil.eval.risk.AppError
import nil.eval.risk.domain.interfaces.LinkRepository
import nil.eval.risk.domain.interfaces.TelemetryRepository
import nil.eval.risk.domain.model.SeniorStatus

sealed interface LocationUiState {
    object Idle : LocationUiState
    object Loading : LocationUiState
    object NotLinked : LocationUiState
    data class Error(val message: String) : LocationUiState
}

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val linkRepository: LinkRepository,
    private val telemetryRepository: TelemetryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Loading)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private val _status = MutableStateFlow<SeniorStatus?>(null)
    val status: StateFlow<SeniorStatus?> = _status.asStateFlow()

    init {
        viewModelScope.launch {
            val seniorUid = linkRepository.getLinkedSeniorUid()
            if (seniorUid == null) {
                _uiState.value = LocationUiState.NotLinked
                return@launch
            }

            _uiState.value = LocationUiState.Idle
            telemetryRepository.observeSeniorStatus(seniorUid)
                .catch { _uiState.value = LocationUiState.Error(AppError.Network.message) }
                .collect { _status.value = it }
        }
    }

    fun resetUiState() {
        _uiState.value = LocationUiState.Idle
    }
}
