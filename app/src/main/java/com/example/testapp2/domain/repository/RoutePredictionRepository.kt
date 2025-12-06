package com.example.testapp2.domain.repository

import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.model.RoutePrediction

/**
 * Repository interface for route prediction operations
 */
interface RoutePredictionRepository {

    /**
     * Predict optimal route with current conditions
     */
    suspend fun predictRoute(
        route: Route,
        currentTime: java.time.LocalDateTime = java.time.LocalDateTime.now()
    ): Result<RoutePrediction>

    /**
     * Get alternative routes for a given route
     */
    suspend fun getAlternativeRoutes(routeId: String): Result<List<Route>>

    /**
     * Get current traffic updates
     */
    suspend fun getCurrentTrafficUpdates(): Result<List<TrafficUpdate>>

    /**
     * Get route prediction with traffic considerations
     */
    suspend fun predictRouteWithTraffic(route: Route): Result<RoutePrediction>

    /**
     * Refresh traffic data from remote source
     */
    suspend fun refreshTrafficData(): Result<Unit>
}

/**
 * Data class for traffic updates
 */
data class TrafficUpdate(
    val eventId: String,
    val type: String,
    val location: String,
    val impact: Double,
    val description: String,
    val severity: String,
    val affectedRoutes: List<String>
)
