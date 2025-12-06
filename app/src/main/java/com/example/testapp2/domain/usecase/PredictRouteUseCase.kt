package com.example.testapp2.domain.usecase

import com.example.testapp2.domain.model.*
import com.example.testapp2.domain.repository.RoutePredictionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime

/**
 * Use case for predicting optimal routes using heuristic estimation engine
 * Considers time-of-day patterns, historical variability, and transport dynamics
 */
class PredictRouteUseCase(
    private val routePredictionRepository: RoutePredictionRepository
) {

    /**
     * Predict optimal route with current conditions
     */
    suspend operator fun invoke(
        route: Route,
        currentTime: LocalDateTime = LocalDateTime.now()
    ): Flow<Result<RoutePrediction>> = flow {
        try {
            // First try repository prediction
            val repositoryResult = routePredictionRepository.predictRoute(route, currentTime)

            if (repositoryResult.isSuccess) {
                emit(repositoryResult)
                return@flow
            }

            // Fallback to local heuristic calculation
            val localPrediction = calculateLocalRoutePrediction(route, currentTime)
            emit(Result.success(localPrediction))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * Local heuristic route prediction engine
     * Uses time-of-day patterns, traffic analysis, and historical data
     */
    private suspend fun calculateLocalRoutePrediction(
        route: Route,
        currentTime: LocalDateTime
    ): RoutePrediction {
        val hourOfDay = currentTime.hour
        val dayOfWeek = currentTime.dayOfWeek.value

        // Analyze current conditions
        val routeFactors = analyzeCurrentConditions(route, hourOfDay, dayOfWeek)

        // Calculate estimated duration with traffic considerations
        val baseDuration = route.estimatedDurationMinutes
        val trafficDelay = calculateTrafficDelay(route, routeFactors.trafficLevel, hourOfDay)
        val totalDuration = baseDuration + trafficDelay

        // Estimate arrival time
        val estimatedArrivalTime = currentTime.plusMinutes(totalDuration.toLong())

        // Generate alternative routes
        val alternativeRoutes = generateAlternativeRoutes(route, routeFactors)

        // Calculate confidence score based on data availability and conditions
        val confidenceScore = calculateRouteConfidence(routeFactors, alternativeRoutes.size)

        return RoutePrediction(
            route = route,
            estimatedDuration = totalDuration,
            estimatedArrivalTime = estimatedArrivalTime,
            trafficDelay = trafficDelay,
            alternativeRoutes = alternativeRoutes,
            confidenceScore = confidenceScore,
            predictionFactors = routeFactors
        )
    }

    /**
     * Analyze current transport conditions for route prediction
     */
    private fun analyzeCurrentConditions(
        route: Route,
        hourOfDay: Int,
        dayOfWeek: Int
    ): RouteFactors {
        // Time-based analysis
        val timeOfDay = when (hourOfDay) {
            in 4..6 -> TimeOfDay.EARLY_MORNING
            in 7..9 -> TimeOfDay.MORNING_RUSH
            in 10..15 -> TimeOfDay.MIDDAY
            in 16..18 -> TimeOfDay.EVENING_RUSH
            in 19..23, in 0..3 -> TimeOfDay.NIGHT
            else -> TimeOfDay.NORMAL
        }

        // Traffic level based on time and route characteristics
        val trafficLevel = calculateTrafficLevel(.route, hourOfDay, dayOfWeek)

        // Weather consideration (simplified - in real app would use weather API)
        val weatherCondition = WeatherCondition.CLEAR // Default, would be dynamic

        // Road conditions based on route type and location
        val roadConditions = when (route.routeType) {
            RouteType.EXPRESS -> RoadCondition.EXCELLENT
            RouteType.PREMIUM -> RoadCondition.GOOD
            else -> RoadCondition.FAIR
        }

        return RouteFactors(
            trafficLevel = trafficLevel,
            timeOfDay = timeOfDay,
            weatherCondition = weatherCondition,
            roadConditions = roadConditions,
            historicalAverage = 1.0, // Would be calculated from historical data
            currentEvents = emptyList() // Would be fetched from traffic API
        )
    }

    /**
     * Calculate traffic level based on route, time, and day
     */
    private fun calculateTrafficLevel(
        route: Route,
        hourOfDay: Int,
        dayOfWeek: Int
    ): TrafficLevel {
        // Base traffic level depends on route type and time
        val baseLevel = when {
            route.routeType == RouteType.EXPRESS -> TrafficLevel.LIGHT
            hourOfDay in 7..9 || hourOfDay in 17..19 -> TrafficLevel.HEAVY // Rush hours
            hourOfDay in 10..15 -> TrafficLevel.NORMAL // Midday
            dayOfWeek >= 6 -> TrafficLevel.MODERATE // Weekend
            else -> TrafficLevel.NORMAL
        }

        // Adjust for route-specific factors
        return when {
            route.distanceKm > 15.0 -> TrafficLevel.SEVERE // Long routes have more traffic issues
            route.origin.name.contains("CBD", ignoreCase = true) -> TrafficLevel.HEAVY // CBD routes busy
            else -> baseLevel
        }
    }

    /**
     * Calculate traffic delay in minutes
     */
    private fun calculateTrafficDelay(
        route: Route,
        trafficLevel: TrafficLevel,
        hourOfDay: Int
    ): Int {
        val baseDelay = when (trafficLevel) {
            TrafficLevel.LIGHT -> 0
            TrafficLevel.NORMAL -> 5
            TrafficLevel.MODERATE -> 10
            TrafficLevel.HEAVY -> 20
            TrafficLevel.SEVERE -> 35
        }

        // Additional delay for peak hours and route characteristics
        val peakHourMultiplier = if (hourOfDay in 7..9 || hourOfDay in 17..19) 1.5 else 1.0
        val routeMultiplier = when (route.routeType) {
            RouteType.STANDARD -> 1.2
            RouteType.EXPRESS -> 0.8
            RouteType.PREMIUM -> 0.9
        }

        return (baseDelay * peakHourMultiplier * routeMultiplier).toInt()
    }

    /**
     * Generate alternative routes with different advantages
     */
    private fun generateAlternativeRoutes(
        originalRoute: Route,
        factors: RouteFactors
    ): List<AlternativeRoute> {
        val alternatives = mutableListOf<AlternativeRoute>()

        // Alternative 1: Express route (if current is standard)
        if (originalRoute.routeType == RouteType.STANDARD) {
            val expressRoute = originalRoute.copy(
                routeType = RouteType.EXPRESS,
                estimatedDurationMinutes = (originalRoute.estimatedDurationMinutes * 0.85).toInt()
            )
            alternatives.add(AlternativeRoute(
                route = expressRoute,
                totalTimeMinutes = expressRoute.estimatedDurationMinutes,
                reason = "Express service - faster but may cost more",
                advantage = RouteAdvantage.FASTER
            ))
        }

        // Alternative 2: Route with fewer stops
        if (originalRoute.stops.size > 2) {
            val directRoute = originalRoute.copy(
                stops = originalRoute.stops.take(1), // Keep only first stop
                estimatedDurationMinutes = (originalRoute.estimatedDurationMinutes * 0.9).toInt()
            )
            alternatives.add(AlternativeRoute(
                route = directRoute,
                totalTimeMinutes = directRoute.estimatedDurationMinutes,
                reason = "Direct route with fewer stops",
                advantage = RouteAdvantage.FASTER
            ))
        }

        // Alternative 3: Scenic route (longer but potentially less traffic)
        val scenicRoute = originalRoute.copy(
            estimatedDurationMinutes = (originalRoute.estimatedDurationMinutes * 1.1).toInt()
        )
        alternatives.add(AlternativeRoute(
            route = scenicRoute,
            totalTimeMinutes = scenicRoute.estimatedDurationMinutes,
            reason = "Alternative path - may have less traffic",
            advantage = RouteAdvantage.LESS_TRAFFIC
        ))

        return alternatives.take(3) // Limit to 3 alternatives
    }

    /**
     * Calculate confidence score for route prediction
     */
    private fun calculateRouteConfidence(
        factors: RouteFactors,
        alternativeCount: Int
    ): Double {
        var confidence = 0.75 // Base confidence

        // Higher confidence with more alternatives available
        confidence += (alternativeCount * 0.05).coerceAtMost(0.15)

        // Adjust based on traffic conditions
        confidence += when (factors.trafficLevel) {
            TrafficLevel.LIGHT -> 0.08
            TrafficLevel.NORMAL -> 0.05
            TrafficLevel.MODERATE -> 0.02
            TrafficLevel.HEAVY -> -0.05
            TrafficLevel.SEVERE -> -0.10
        }

        // Adjust based on time of day certainty
        confidence += when (factors.timeOfDay) {
            TimeOfDay.MIDDAY -> 0.05 // Most predictable
            TimeOfDay.EARLY_MORNING -> 0.02
            TimeOfDay.NIGHT -> 0.02
            else -> 0.0 // Rush hours are less predictable
        }

        return confidence.coerceIn(0.55, 0.95) // Ensure meets minimum requirements
    }
}