package com.example.testapp2.data.repository

import com.example.testapp2.data.local.dao.RouteDao
import com.example.testapp2.data.local.entity.RouteEntity
import com.example.testapp2.data.remote.api.MatatuApiService
import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.repository.RouteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

/**
 * Implementation of RouteRepository
 * Handles data operations for routes from both local and remote sources
 */
class RouteRepositoryImpl(
    private val routeDao: RouteDao,
    private val apiService: MatatuApiService
) : RouteRepository {

    override fun getAllActiveRoutes(): Flow<List<Route>> {
        return routeDao.getAllActiveRoutes()
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getRouteById(routeId: String): Route? {
        return routeDao.getRouteById(routeId)?.toDomain()
    }

    override suspend fun getRoutesFromLocation(originId: String): List<Route> {
        return routeDao.getRoutesFromLocation(originId)
            .map { it.toDomain() }
    }

    override suspend fun getRoutesToLocation(destinationId: String): List<Route> {
        return routeDao.getRoutesToLocation(destinationId)
            .map { it.toDomain() }
    }

    override suspend fun getDirectRoutesBetweenLocations(
        originId: String,
        destinationId: String
    ): List<Route> {
        return routeDao.getDirectRoutesBetweenLocations(originId, destinationId)
            .map { it.toDomain() }
    }

    override suspend fun searchRoutes(originId: String, destinationId: String): List<Route> {
        // Try remote API first
        return try {
            val response = apiService.searchRoutes(originId, destinationId)
            if (response.isSuccessful) {
                response.body()?.map { it.toDomain() } ?: emptyList()
            } else {
                // Fallback to local search
                getDirectRoutesBetweenLocations(originId, destinationId)
            }
        } catch (e: Exception) {
            // Fallback to local search
            getDirectRoutesBetweenLocations(originId, destinationId)
        }
    }

    override suspend fun getRoutesByType(routeType: String): List<Route> {
        return routeDao.getRoutesByType(routeType)
            .map { it.toDomain() }
    }

    override suspend fun refreshRoutes(): Result<Unit> {
        return try {
            val response = apiService.getAllRoutes()
            if (response.isSuccessful) {
                val routes = response.body() ?: emptyList()
                val entities = routes.map { RouteEntity.fromDomain(it) }
                routeDao.insertRoutes(entities)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to refresh routes: ${'$'}{response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPopularRoutes(limit: Int): List<Route> {
        return routeDao.getAllActiveRoutes().first().take(limit).map { it.toDomain() }
    }
}