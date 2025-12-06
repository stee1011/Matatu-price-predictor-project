package com.example.testapp2.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing route prediction results
 */
data class RoutePrediction(
    val route: Route,
    val estimatedDuration: Int, // minutes
    val estimatedArrivalTime: LocalDateTime,
    val trafficDelay: Int = 0, // additional minutes due to traffic
    val alternativeRoutes: List<AlternativeRoute> = emptyList(),
    val confidenceScore: Double = 0.85, // Default 85% accuracy requirement
    val predictionFactors: RouteFactors = RouteFactors()
) {
    /**
     * Get the optimal route based on current conditions
     */
    fun getOptimalRoute(): Route {
        return alternativeRoutes.minByOrNull { it.totalTimeMinutes }
            ?.route ?: route
    }

    /**
     * Check if prediction meets accuracy requirement
     */
    fun meetsAccuracyRequirement(): Boolean = confidenceScore >= 0.85

    /**
     * Get total estimated time including traffic delays
     */
    val totalEstimatedTimeMinutes: Int = estimatedDuration + trafficDelay
}

data class AlternativeRoute(
    val route: Route,
    val totalTimeMinutes: Int,
    val reason: String, // e.g., "Less traffic", "Shorter distance"
    val advantage: RouteAdvantage
)

enum class RouteAdvantage {
    FASTER, CHEAPER, LESS_TRAFFIC, DIRECT, SCENIC
}

/**
 * Factors affecting route estimation
 */
data class RouteFactors(
    val trafficLevel: TrafficLevel = TrafficLevel.NORMAL,
    val timeOfDay: TimeOfDay = TimeOfDay.NORMAL,
    val weatherCondition: WeatherCondition = WeatherCondition.CLEAR,
    val roadConditions: RoadCondition = RoadCondition.GOOD,
    val historicalAverage: Double = 1.0, // Multiplier based on historical data
    val currentEvents: List<TrafficEvent> = emptyList()
) {
    /**
     * Calculate time multiplier based on all factors
     */
    fun calculateTimeMultiplier(): Double {
        return trafficLevel.multiplier *
               timeOfDay.multiplier *
               weatherCondition.multiplier *
               roadConditions.multiplier *
               historicalAverage
    }
}

enum class TrafficLevel(val multiplier: Double) {
    LIGHT(0.8),      // Free flowing
    NORMAL(1.0),     // Normal traffic
    MODERATE(1.3),   // Some congestion
    HEAVY(1.6),      // Heavy congestion
    SEVERE(2.0)      // Major delays
}

enum class TimeOfDay(val multiplier: Double) {
    EARLY_MORNING(1.1),  // 4-6 AM
    MORNING_RUSH(1.5),   // 7-9 AM
    MIDDAY(1.0),         // 10 AM-4 PM
    EVENING_RUSH(1.4),   // 5-7 PM
    NIGHT(0.9),          // 8 PM-6 AM
    NORMAL(1.0)
}

enum class WeatherCondition(val multiplier: Double) {
    CLEAR(1.0),          // Good weather
    CLOUDY(1.05),        // Slightly affects visibility
    RAINY(1.3),          // Reduces speed, increases caution
    STORMY(1.8),         // Severe weather impact
    FOGGY(2.0)           // Very poor visibility
}

enum class RoadCondition(val multiplier: Double) {
    EXCELLENT(0.9),      // Well-maintained roads
    GOOD(1.0),           // Normal road conditions
    FAIR(1.2),           // Some potholes/damage
    POOR(1.5),           // Significant road damage
    CONSTRUCTION(2.0)    // Road work causing delays
}

data class TrafficEvent(
    val type: TrafficEventType,
    val location: Location,
    val impact: Double, // Time multiplier for this event
    val description: String
)

enum class TrafficEventType {
    ACCIDENT, CONSTRUCTION, ROAD_CLOSURE, EVENT, WEATHER, OTHER
}
