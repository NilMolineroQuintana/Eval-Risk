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
import org.maplibre.spatialk.geojson.Position

sealed interface GeofenceUiState {
    object Idle : GeofenceUiState
    object Loading : GeofenceUiState
    data class Success(val position: Position) : GeofenceUiState
    data class Error(val message: String) : GeofenceUiState
}

@HiltViewModel
class GeofenceViewModel @Inject constructor(
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GeofenceUiState>(GeofenceUiState.Idle)
    val uiState: StateFlow<GeofenceUiState> = _uiState.asStateFlow()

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
}