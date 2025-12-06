package com.example.testapp2.domain.model

/**
 * Domain model representing a Matatu route
 */
data class Route(
    val id: String,
    val name: String,
    val origin: Location,
    val destination: Location,
    val distanceKm: Double,
    val estimatedDurationMinutes: Int,
    val stops: List<Location> = emptyList(),
    val routeType: RouteType = RouteType.STANDARD,
    val isActive: Boolean = true
) {
    /**
     * Calculate total route distance including all stops
     */
    fun getTotalDistanceKm(): Double {
        if (stops.isEmpty()) return distanceKm

        var totalDistance = 0.0
        var currentLocation = origin

        stops.forEach { stop ->
            totalDistance += currentLocation.distanceTo(stop)
            currentLocation = stop
        }

        totalDistance += currentLocation.distanceTo(destination)
        return totalDistance
    }
}

enum class RouteType {
    STANDARD, EXPRESS, PREMIUM
}
