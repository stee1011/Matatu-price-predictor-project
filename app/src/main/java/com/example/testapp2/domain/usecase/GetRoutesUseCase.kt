package com.example.testapp2.domain.usecase

import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.repository.RouteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Use case for getting routes
 */
class GetRoutesUseCase(
    private val routeRepository: RouteRepository
) {

    /**
     * Get all active routes
     */
    operator fun invoke(): Flow<List<Route>> {
        return routeRepository.getAllActiveRoutes()
    }

    /**
     * Search routes between locations
     */
    suspend fun searchRoutes(
        originId: String,
        destinationId: String
    ): Flow<Result<List<Route>>> = flow {
        try {
            val routes = routeRepository.searchRoutes(originId, destinationId)
            emit(Result.success(routes))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * Get route by ID
     */
    suspend fun getRouteById(routeId: String): Flow<Result<Route?>> = flow {
        try {
            val route = routeRepository.getRouteById(routeId)
            emit(Result.success(route))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * Get popular routes
     */
    suspend fun getPopularRoutes(limit: Int = 10): Flow<Result<List<Route>>> = flow {
        try {
            val routes = routeRepository.getPopularRoutes(limit)
            emit(Result.success(routes))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * Refresh routes from remote source
     */
    suspend fun refreshRoutes(): Flow<Result<Unit>> = flow {
        try {
            val result = routeRepository.refreshRoutes()
            emit(result)
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
