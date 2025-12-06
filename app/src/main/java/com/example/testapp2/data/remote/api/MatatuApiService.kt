package com.example.testapp2.data.remote.api

import com.example.testapp2.data.remote.dto.RouteDto
import com.example.testapp2.data.remote.dto.FarePredictionDto
import com.example.testapp2.data.remote.dto.TrafficUpdateDto
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit API service interface for Matatu data
 * Note: This is a mock interface for demonstration purposes
 */
interface MatatuApiService {

    @GET("routes")
    suspend fun getAllRoutes(): Response<List<RouteDto>>

    @GET("routes/{routeId}")
    suspend fun getRouteById(@Path("routeId") routeId: String): Response<RouteDto>

    @GET("routes/search")
    suspend fun searchRoutes(
        @Query("origin") originId: String,
        @Query("destination") destinationId: String
    ): Response<List<RouteDto>>

    @POST("fare/predict")
    suspend fun predictFare(@Body request: FarePredictionRequest): Response<FarePredictionDto>

    @GET("traffic/current")
    suspend fun getCurrentTrafficUpdates(): Response<List<TrafficUpdateDto>>

    @GET("routes/{routeId}/alternatives")
    suspend fun getAlternativeRoutes(@Path("routeId") routeId: String): Response<List<RouteDto>>

    @POST("routes/popular")
    suspend fun getPopularRoutes(@Body request: PopularRoutesRequest): Response<List<RouteDto>>
}

/**
 * Request DTOs for API calls
 */
data class FarePredictionRequest(
    val routeId: String,
    val timeOfDay: Int, // Hour of day (0-23)
    val dayOfWeek: Int, // Day of week (1-7)
    val trafficLevel: String,
    val demandLevel: String,
    val weatherCondition: String = "clear"
)

data class PopularRoutesRequest(
    val limit: Int = 10,
    val timeOfDay: Int? = null,
    val dayOfWeek: Int? = null
)
