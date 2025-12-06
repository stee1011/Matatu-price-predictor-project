package com.example.testapp2.presentation.viewmodel

import com.example.testapp2.domain.model.Fare
import com.example.testapp2.domain.model.Location
import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.model.RoutePrediction

/**
 * UI State for the Route selection screen
 */
data class RouteUiState(
    val routes: List<Route> = emptyList(),
    val selectedOrigin: Location? = null,
    val selectedDestination: Location? = null,
    val availableRoutes: List<Route> = emptyList(),
    val selectedRoute: Route? = null,
    val farePrediction: Fare? = null,
    val routePrediction: RoutePrediction? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /**
     * Check if origin and destination are selected
     */
    val hasValidSelection: Boolean
        get() = selectedOrigin != null && selectedDestination != null

    /**
     * Check if a route is selected
     */
    val hasSelectedRoute: Boolean
        get() = selectedRoute != null

    /**
     * Check if predictions are available
     */
    val hasPredictions: Boolean
        get() = farePrediction != null && routePrediction != null

    /**
     * Get fare prediction accuracy status
     */
    val fareAccuracyStatus: String
        get() = when {
            farePrediction == null -> "No prediction available"
            farePrediction.confidenceScore >= 0.85 -> "High accuracy (≥85%)"
            farePrediction.confidenceScore >= 0.70 -> "Good accuracy (≥70%)"
            else -> "Low accuracy (<70%)"
        }

    /**
     * Get route prediction accuracy status
     */
    val routeAccuracyStatus: String
        get() = when {
            routePrediction == null -> "No prediction available"
            routePrediction.confidenceScore >= 0.85 -> "High accuracy (≥85%)"
            routePrediction.confidenceScore >= 0.70 -> "Good accuracy (≥70%)"
            else -> "Low accuracy (<70%)"
        }
}
