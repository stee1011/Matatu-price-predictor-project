package com.example.testapp2.data.remote.dto

import com.example.testapp2.domain.model.Fare
import com.example.testapp2.domain.model.FareFactors
import java.time.LocalDateTime

/**
 * DTO for Fare Prediction API responses
 */
data class FarePredictionDto(
    val routeId: String,
    val baseFare: Double,
    val predictedFare: Double,
    val confidenceScore: Double,
    val timestamp: String? = null,
    val factors: FareFactorsDto = FareFactorsDto(),
    val fareRange: FareRangeDto? = null,
    val modelVersion: String = "1.0"
) {
    /**
     * Convert DTO to domain model
     */
    fun toDomain(): Fare {
        val parsedTimestamp = timestamp?.let {
            try {
                LocalDateTime.parse(it)
            } catch (e: Exception) {
                LocalDateTime.now()
            }
        } ?: LocalDateTime.now()

        return Fare(
            routeId = routeId,
            baseFare = baseFare,
            predictedFare = predictedFare,
            confidenceScore = confidenceScore,
            timestamp = parsedTimestamp,
            factors = factors.toDomain()
        )
    }
}

data class FareFactorsDto(
    val distance: Double = 1.0,
    val timeOfDay: String = "NORMAL",
    val dayOfWeek: String = "WEEKDAY",
    val trafficCondition: String = "NORMAL",
    val demandLevel: String = "NORMAL",
    val weatherImpact: Double = 0.0,
    val fuelPriceAdjustment: Double = 0.0
) {
    fun toDomain(): FareFactors {
        return FareFactors(
            distance = distance,
            timeOfDay = parseTimeOfDayFactor(timeOfDay),
            dayOfWeek = parseDayOfWeekFactor(dayOfWeek),
            trafficCondition = parseTrafficFactor(trafficCondition),
            demandLevel = parseDemandFactor(demandLevel),
            weatherImpact = weatherImpact,
            fuelPriceAdjustment = fuelPriceAdjustment
        )
    }

    private fun parseTimeOfDayFactor(value: String) = when (value) {
        "EARLY_MORNING" -> com.example.testapp2.domain.model.TimeOfDayFactor.EARLY_MORNING
        "MORNING_PEAK" -> com.example.testapp2.domain.model.TimeOfDayFactor.MORNING_PEAK
        "MIDDAY" -> com.example.testapp2.domain.model.TimeOfDayFactor.MIDDAY
        "EVENING_PEAK" -> com.example.testapp2.domain.model.TimeOfDayFactor.EVENING_PEAK
        "NIGHT" -> com.example.testapp2.domain.model.TimeOfDayFactor.NIGHT
        else -> com.example.testapp2.domain.model.TimeOfDayFactor.NORMAL
    }

    private fun parseDayOfWeekFactor(value: String) = when (value) {
        "WEEKEND" -> com.example.testapp2.domain.model.DayOfWeekFactor.WEEKEND
        "PUBLIC_HOLIDAY" -> com.example.testapp2.domain.model.DayOfWeekFactor.PUBLIC_HOLIDAY
        else -> com.example.testapp2.domain.model.DayOfWeekFactor.WEEKDAY
    }

    private fun parseTrafficFactor(value: String) = when (value) {
        "LIGHT" -> com.example.testapp2.domain.model.TrafficFactor.LIGHT
        "HEAVY" -> com.example.testapp2.domain.model.TrafficFactor.HEAVY
        "SEVERE" -> com.example.testapp2.domain.model.TrafficFactor.SEVERE
        else -> com.example.testapp2.domain.model.TrafficFactor.NORMAL
    }

    private fun parseDemandFactor(value: String) = when (value) {
        "LOW" -> com.example.testapp2.domain.model.DemandFactor.LOW
        "HIGH" -> com.example.testapp2.domain.model.DemandFactor.HIGH
        "PEAK" -> com.example.testapp2.domain.model.DemandFactor.PEAK
        else -> com.example.testapp2.domain.model.DemandFactor.NORMAL
    }
}

data class FareRangeDto(
    val minFare: Double,
    val maxFare: Double,
    val averageFare: Double
)
