package com.tyshko.rysporty.feature.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.common.getOrNull
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.usecase.event.GetEventMapPointsUseCase
import com.tyshko.domain.usecase.location.GetCurrentLocationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapUiState(
    val points: List<EventMapPoint> = emptyList(),
    val userLocation: GeoPoint? = null,
    val isLoading: Boolean = false,
    val message: DomainError? = null
)

class MapViewModel(
    private val getEventMapPoints: GetEventMapPointsUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MapUiState())
    val state: StateFlow<MapUiState> = _state.asStateFlow()

    init {
        locateUser()
    }

    fun locateUser() {
        viewModelScope.launch {
            val location = getCurrentLocation().getOrNull()
            _state.update { it.copy(userLocation = location ?: it.userLocation) }
            load(center = location, radiusKm = EventFilter.DEFAULT_MAP_RADIUS_KM)
        }
    }

    /** Loads events around the visible map area. */
    fun load(center: GeoPoint?, radiusKm: Double) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = getEventMapPoints(EventFilter(location = center, radiusKm = radiusKm))
            _state.update { state ->
                when (result) {
                    is AppResult.Success -> state.copy(isLoading = false, points = result.data)
                    is AppResult.Failure -> state.copy(isLoading = false, message = result.error)
                }
            }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }
}
