package nil.eval.risk.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
            while (true) {
                val seniorUid = linkRepository.getLinkedSeniorUid()
                if (seniorUid == null) {
                    _uiState.value = LocationUiState.NotLinked
                    return@launch
                }

                _uiState.value = LocationUiState.Idle
                try {
                    telemetryRepository.observeSeniorStatus(seniorUid).collect { _status.value = it }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Se ha cortado la escucha del Senior", e)
                    _uiState.value = LocationUiState.Error(AppError.Network.message)
                    delay(RETRY_DELAY_MS)
                }
            }
        }
    }

    fun resetUiState() {
        _uiState.value = LocationUiState.Idle
    }

    companion object {
        private const val TAG = "LocationViewModel"
        private const val RETRY_DELAY_MS = 30_000L
    }
}
