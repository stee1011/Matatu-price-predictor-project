package com.example.testapp2.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testapp2.domain.model.Location
import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.usecase.GetRoutesUseCase
import com.example.testapp2.domain.usecase.PredictFareUseCase
import com.example.testapp2.domain.usecase.PredictRouteUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * ViewModel for route selection and fare/route prediction
 */
class RouteViewModel(
    private val getRoutesUseCase: GetRoutesUseCase,
    private val predictFareUseCase: PredictFareUseCase,
    private val predictRouteUseCase: PredictRouteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RouteUiState())
    val uiState: StateFlow<RouteUiState> = _uiState.asStateFlow()

    private val _routes = MutableStateFlow<List<Route>>(emptyList())
    val routes: StateFlow<List<Route>> = _routes.asStateFlow()

    init {
        loadRoutes()
    }

    /**
     * Load all available routes
     */
    private fun loadRoutes() {
        viewModelScope.launch {
            getRoutesUseCase().collect { routeList ->
                _routes.value = routeList
            }
        }
    }

    /**
     * Set selected origin location
     */
    fun setOriginLocation(location: Location) {
        _uiState.update { it.copy(
            selectedOrigin = location,
            selectedRoute = null,
            farePrediction = null,
            routePrediction = null,
            isLoading = false
        )}
        findAvailableRoutes()
    }

    /**
     * Set selected destination location
     */
    fun setDestinationLocation(location: Location) {
        _uiState.update { it.copy(
            selectedDestination = location,
            selectedRoute = null,
            farePrediction = null,
            routePrediction = null,
            isLoading = false
        )}
        findAvailableRoutes()
    }

    /**
     * Find available routes between selected locations
     */
    private fun findAvailableRoutes() {
        val origin = _uiState.value.selectedOrigin
        val destination = _uiState.value.selectedDestination

        if (origin != null && destination != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                try {
                    getRoutesUseCase.searchRoutes(origin.id, destination.id)
                        .collect { result ->
                            result.fold(
                                onSuccess = { availableRoutes ->
                                    _uiState.update { state ->
                                        state.copy(
                                            availableRoutes = availableRoutes,
                                            isLoading = false,
                                            error = null
                                        )
                                    }
                                },
                                onFailure = { error ->
                                    _uiState.update { state ->
                                        state.copy(
                                            availableRoutes = emptyList(),
                                            isLoading = false,
                                            error = error.message ?: "Failed to find routes"
                                        )
                                    }
                                }
                            )
                        }
                } catch (e: Exception) {
                    _uiState.update { it.copy(
                        availableRoutes = emptyList(),
                        isLoading = false,
                        error = e.message ?: "Unknown error occurred"
                    )}
                }
            }
        }
    }

    /**
     * Select a specific route
     */
    fun selectRoute(route: Route) {
        _uiState.update { it.copy(selectedRoute = route) }
        predictFareAndRoute(route)
    }

    /**
     * Predict fare and route for selected route
     */
    private fun predictFareAndRoute(route: Route) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // Predict fare with default factors (would be enhanced with real-time data)
                val defaultFactors = com.example.testapp2.domain.model.FareFactors(distance = route.distanceKm)
                predictFareUseCase(route.id, defaultFactors).collect { fareResult ->
                    fareResult.fold(
                        onSuccess = { fare ->
                            _uiState.update { it.copy(farePrediction = fare) }
                        },
                        onFailure = { error ->
                            _uiState.update { it.copy(
                                error = "Fare prediction failed: ${error.message}",
                                isLoading = false
                            )}
                        }
                    )
                }

                // Predict route
                predictRouteUseCase(route, LocalDateTime.now()).collect { routeResult ->
                    routeResult.fold(
                        onSuccess = { routePrediction ->
                            _uiState.update { it.copy(
                                routePrediction = routePrediction,
                                isLoading = false
                            )}
                        },
                        onFailure = { error ->
                            _uiState.update { it.copy(
                                error = "Route prediction failed: ${error.message}",
                                isLoading = false
                            )}
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    error = e.message ?: "Prediction failed",
                    isLoading = false
                )}
            }
        }
    }

    /**
     * Clear current selection
     */
    fun clearSelection() {
        _uiState.update {
            RouteUiState(
                routes = _routes.value
            )
        }
    }

    /**
     * Refresh routes from remote source
     */
    fun refreshRoutes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            getRoutesUseCase.refreshRoutes().collect { result ->
                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(
                            isLoading = false,
                            error = null
                        )}
                    },
                    onFailure = { error ->
                        _uiState.update { it.copy(
                            isLoading = false,
                            error = "Failed to refresh routes: ${error.message}"
                        )}
                    }
                )
            }
        }
    }
}
