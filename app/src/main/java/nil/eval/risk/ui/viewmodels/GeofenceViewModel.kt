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
import nil.eval.risk.domain.interfaces.LocationRepository
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.service.TelemetryManager
import org.maplibre.spatialk.geojson.Position

sealed interface GeofenceUiState {
    object Idle : GeofenceUiState
    object Loading : GeofenceUiState
    data class Success(val position: Position) : GeofenceUiState
    object Saved : GeofenceUiState
    data class Error(val message: String) : GeofenceUiState
}

@HiltViewModel
class GeofenceViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val userRepository: UserRepository,
    private val telemetryManager: TelemetryManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<GeofenceUiState>(GeofenceUiState.Idle)
    val uiState: StateFlow<GeofenceUiState> = _uiState.asStateFlow()

    private val _zone = MutableStateFlow<SafeZone?>(null)
    val zone: StateFlow<SafeZone?> = _zone.asStateFlow()

    init {
        viewModelScope.launch {
            _zone.value = userRepository.getSafeZone()
        }
    }

    fun resetUiState() {
        _uiState.value = GeofenceUiState.Idle
    }

    fun search(query: String) {
        if (query.isBlank()) {
            _uiState.value = GeofenceUiState.Error(AppError.MissingFields.message)
            return
        }
        if (_uiState.value is GeofenceUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = GeofenceUiState.Loading

            val position = locationRepository.search(query)

            _uiState.value = if (position != null) {
                GeofenceUiState.Success(position)
            } else {
                GeofenceUiState.Error(AppError.Location.NotFound.message)
            }
        }
    }

    fun saveZone(center: Position, radius: Float) {
        viewModelScope.launch {
            val zone = SafeZone(latitude = center.latitude, longitude = center.longitude, radius = radius)
            val result = userRepository.saveSafeZone(zone)

            _uiState.value = if (result == AppError.Ok) {
                telemetryManager.registerGeofence()
                GeofenceUiState.Saved
            } else {
                GeofenceUiState.Error(result.message)
            }
        }
    }
}