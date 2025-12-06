package com.example.testapp2.domain.model

import java.time.LocalDateTime

/**
 * Domain model representing a fare prediction
 */
data class Fare(
    val routeId: String,
    val baseFare: Double,
    val predictedFare: Double,
    val confidenceScore: Double, // 0.0 to 1.0, represents prediction accuracy
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val factors: FareFactors = FareFactors()
) {
    /**
     * Get fare range based on confidence score
     */
    fun getFareRange(): FareRange {
        val margin = (1.0 - confidenceScore) * predictedFare * 0.2 // 20% max variance
        return FareRange(
            minFare = (predictedFare - margin).coerceAtLeast(baseFare),
            maxFare = predictedFare + margin
        )
    }

    /**
     * Check if prediction meets 85% accuracy requirement
     */
    fun meetsAccuracyRequirement(): Boolean = confidenceScore >= 0.85
}

data class FareRange(
    val minFare: Double,
    val maxFare: Double
) {
    val averageFare: Double = (minFare + maxFare) / 2
}

/**
 * Factors affecting fare calculation
 */
data class FareFactors(
    val distance: Double = 1.0,
    val timeOfDay: TimeOfDayFactor = TimeOfDayFactor.NORMAL,
    val dayOfWeek: DayOfWeekFactor = DayOfWeekFactor.WEEKDAY,
    val trafficCondition: TrafficFactor = TrafficFactor.NORMAL,
    val demandLevel: DemandFactor = DemandFactor.NORMAL,
    val weatherImpact: Double = 0.0, // -1.0 to 1.0, negative for better weather
    val fuelPriceAdjustment: Double = 0.0 // Additional cost due to fuel prices
) {
    /**
     * Calculate total fare multiplier based on all factors
     */
    fun calculateMultiplier(): Double {
        return distance *
               timeOfDay.multiplier *
               dayOfWeek.multiplier *
               trafficCondition.multiplier *
               demandLevel.multiplier *
               (1.0 + weatherImpact) *
               (1.0 + fuelPriceAdjustment)
    }
}

enum class TimeOfDayFactor(val multiplier: Double) {
    EARLY_MORNING(1.2),  // 5-7 AM - Peak morning rush
    MORNING_PEAK(1.3),   // 7-9 AM - Heavy traffic
    MIDDAY(0.9),         // 11 AM-3 PM - Lower demand
    EVENING_PEAK(1.25),  // 5-7 PM - Evening rush
    NIGHT(1.4),          // 8 PM-5 AM - Night surcharge
    NORMAL(1.0)          // Default
}

enum class DayOfWeekFactor(val multiplier: Double) {
    WEEKDAY(1.0),        // Monday-Friday
    WEEKEND(1.1),        // Saturday-Sunday
    PUBLIC_HOLIDAY(1.5)  // Special rates
}

enum class TrafficFactor(val multiplier: Double) {
    LIGHT(0.9),          // Free flowing traffic
    NORMAL(1.0),         // Normal traffic
    HEAVY(1.2),          // Congested traffic
    SEVERE(1.5)          // Major congestion/delays
}

enum class DemandFactor(val multiplier: Double) {
    LOW(0.8),            // Few passengers
    NORMAL(1.0),         // Normal demand
    HIGH(1.3),           // High demand
    PEAK(1.6)            // Maximum capacity
}
