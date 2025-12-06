package com.example.testapp2.domain.repository

import com.example.testapp2.domain.model.Route
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for route operations
 */
interface RouteRepository {

    /**
     * Get all active routes as a flow
     */
    fun getAllActiveRoutes(): Flow<List<Route>>

    /**
     * Get route by ID
     */
    suspend fun getRouteById(routeId: String): Route?

    /**
     * Get routes starting from a specific location
     */
    suspend fun getRoutesFromLocation(originId: String): List<Route>

    /**
     * Get routes going to a specific location
     */
    suspend fun getRoutesToLocation(destinationId: String): List<Route>

    /**
     * Get direct routes between two locations
     */
    suspend fun getDirectRoutesBetweenLocations(
        originId: String,
        destinationId: String
    ): List<Route>

    /**
     * Search routes by origin and destination
     */
    suspend fun searchRoutes(originId: String, destinationId: String): List<Route>

    /**
     * Get routes by type
     */
    suspend fun getRoutesByType(routeType: String): List<Route>

    /**
     * Refresh routes from remote source
     */
    suspend fun refreshRoutes(): Result<Unit>

    /**
     * Get popular routes for current time
     */
    suspend fun getPopularRoutes(limit: Int = 10): List<Route>
}
