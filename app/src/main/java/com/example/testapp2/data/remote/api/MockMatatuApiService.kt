
package com.example.testapp2.data.remote.api

import com.example.testapp2.data.remote.dto.FarePredictionDto
import com.example.testapp2.data.remote.dto.LocationDto
import com.example.testapp2.data.remote.dto.RouteDto
import com.example.testapp2.data.remote.dto.TrafficUpdateDto
import retrofit2.Response

class MockMatatuApiService : MatatuApiService {

    private val routes = listOf(
        RouteDto(
            id = "route-1",
            name = "Route 1",
            origin = LocationDto("loc-1", "CBD", -1.286389, 36.817223, "Central Business District"),
            destination = LocationDto("loc-2", "Westlands", -1.266, 36.802, "Westlands"),
            distanceKm = 5.2,
            estimatedDurationMinutes = 25,
        ),
        RouteDto(
            id = "route-2",
            name = "Route 2",
            origin = LocationDto("loc-3", "Kilimani", -1.288, 36.78, "Kilimani"),
            destination = LocationDto("loc-1", "CBD", -1.286389, 36.817223, "Central Business District"),
            distanceKm = 6.8,
            estimatedDurationMinutes = 35,
        )
    )

    override suspend fun getAllRoutes(): Response<List<RouteDto>> {
        return Response.success(routes)
    }

    override suspend fun getRouteById(routeId: String): Response<RouteDto> {
        return Response.success(routes.first { it.id == routeId })
    }

    override suspend fun searchRoutes(originId: String, destinationId: String): Response<List<RouteDto>> {
        return Response.success(routes.filter {
            it.origin.id == originId && it.destination.id == destinationId
        })
    }

    override suspend fun predictFare(request: FarePredictionRequest): Response<FarePredictionDto> {
        return Response.success(
            FarePredictionDto(
                routeId = request.routeId,
                baseFare = 80.0,
                predictedFare = 100.0,
                confidenceScore = 0.85
            )
        )
    }

    override suspend fun getCurrentTrafficUpdates(): Response<List<TrafficUpdateDto>> {
        return Response.success(emptyList())
    }

    override suspend fun getAlternativeRoutes(routeId: String): Response<List<RouteDto>> {
        return Response.success(emptyList())
    }

    override suspend fun getPopularRoutes(request: PopularRoutesRequest): Response<List<RouteDto>> {
        return Response.success(emptyList())
    }
}
