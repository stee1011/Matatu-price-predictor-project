package com.example.testapp2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.testapp2.domain.model.Location
import com.example.testapp2.domain.model.Route
import com.example.testapp2.domain.model.RouteType

/**
 * Room entity for storing route data locally
 */
@Entity(tableName = "routes")
@TypeConverters(RouteConverters::class)
data class RouteEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val originId: String,
    val originName: String,
    val originLatitude: Double,
    val originLongitude: Double,
    val originAddress: String?,
    val destinationId: String,
    val destinationName: String,
    val destinationLatitude: Double,
    val destinationLongitude: Double,
    val destinationAddress: String?,
    val distanceKm: Double,
    val estimatedDurationMinutes: Int,
    val stops: List<Location> = emptyList(),
    val routeType: RouteType = RouteType.STANDARD,
    val isActive: Boolean = true
) {
    /**
     * Convert to domain model
     */
    fun toDomain(): Route {
        return Route(
            id = id,
            name = name,
            origin = Location(
                id = originId,
                name = originName,
                latitude = originLatitude,
                longitude = originLongitude,
                address = originAddress,
                city = "Nairobi" // Default for Matatu routes
            ),
            destination = Location(
                id = destinationId,
                name = destinationName,
                latitude = destinationLatitude,
                longitude = destinationLongitude,
                address = destinationAddress,
                city = "Nairobi"
            ),
            distanceKm = distanceKm,
            estimatedDurationMinutes = estimatedDurationMinutes,
            stops = stops,
            routeType = routeType,
            isActive = isActive
        )
    }

    companion object {
        /**
         * Create entity from domain model
         */
        fun fromDomain(route: Route): RouteEntity {
            return RouteEntity(
                id = route.id,
                name = route.name,
                originId = route.origin.id,
                originName = route.origin.name,
                originLatitude = route.origin.latitude,
                originLongitude = route.origin.longitude,
                originAddress = route.origin.address,
                destinationId = route.destination.id,
                destinationName = route.destination.name,
                destinationLatitude = route.destination.latitude,
                destinationLongitude = route.destination.longitude,
                destinationAddress = route.destination.address,
                distanceKm = route.distanceKm,
                estimatedDurationMinutes = route.estimatedDurationMinutes,
                stops = route.stops,
                routeType = route.routeType,
                isActive = route.isActive
            )
        }
    }
}
