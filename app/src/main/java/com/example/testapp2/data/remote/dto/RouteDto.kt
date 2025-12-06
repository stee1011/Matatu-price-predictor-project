package com.example.testapp2.data.remote.dto

import com.example.testapp2.domain.model.Location
import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.model.RouteType

/**
 * DTO for Route API responses
 */
data class RouteDto(
    val id: String,
    val name: String,
    val origin: LocationDto,
    val destination: LocationDto,
    val distanceKm: Double,
    val estimatedDurationMinutes: Int,
    val stops: List<LocationDto> = emptyList(),
    val routeType: String = "STANDARD",
    val isActive: Boolean = true,
    val popularityScore: Double = 0.0,
    val lastUpdated: String? = null
) {
    /**
     * Convert DTO to domain model
     */
    fun toDomain(): Route {
        return Route(
            id = id,
            name = name,
            origin = origin.toDomain(),
            destination = destination.toDomain(),
            distanceKm = distanceKm,
            estimatedDurationMinutes = estimatedDurationMinutes,
            stops = stops.map { it.toDomain() },
            routeType = try {
                RouteType.valueOf(routeType)
            } catch (e: IllegalArgumentException) {
                RouteType.STANDARD
            },
            isActive = isActive
        )
    }

    companion object {
        /**
         * Create DTO from domain model
         */
        fun fromDomain(route: Route): RouteDto {
            return RouteDto(
                id = route.id,
                name = route.name,
                origin = LocationDto.fromDomain(route.origin),
                destination = LocationDto.fromDomain(route.destination),
                distanceKm = route.distanceKm,
                estimatedDurationMinutes = route.estimatedDurationMinutes,
                stops = route.stops.map { LocationDto.fromDomain(it) },
                routeType = route.routeType.name,
                isActive = route.isActive
            )
        }
    }
}

data class LocationDto(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val city: String = "Nairobi"
) {
    fun toDomain(): Location {
        return Location(
            id = id,
            name = name,
            latitude = latitude,
            longitude = longitude,
            address = address,
            city = city
        )
    }

    companion object {
        fun fromDomain(location: Location): LocationDto {
            return LocationDto(
                id = location.id,
                name = location.name,
                latitude = location.latitude,
                longitude = location.longitude,
                address = location.address,
                city = location.city
            )
        }
    }
}
