package com.example.testapp2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.testapp2.domain.model.*
import java.time.LocalDateTime

/**
 * Room entity for storing historical fare data for ML model training
 */
@Entity(tableName = "historical_fares")
@TypeConverters(FareConverters::class)
data class HistoricalFareEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routeId: String,
    val actualFare: Double,
    val baseFare: Double,
    val timestamp: LocalDateTime,
    val dayOfWeek: Int, // 1-7 (Monday-Sunday)
    val hourOfDay: Int, // 0-23
    val distanceKm: Double,
    val trafficLevel: String, // Stored as string for flexibility
    val demandLevel: String,
    val weatherCondition: String,
    val isHoliday: Boolean = false,
    val fuelPrice: Double? = null,
    val passengerCount: Int = 1
) {
    /**
     * Convert to domain fare factors for prediction
     */
    fun toFareFactors(): FareFactors {
        return FareFactors(
            distance = distanceKm,
            timeOfDay = when (hourOfDay) {
                in 5..6 -> TimeOfDayFactor.EARLY_MORNING
                in 7..9 -> TimeOfDayFactor.MORNING_PEAK
                in 11..14 -> TimeOfDayFactor.MIDDAY
                in 17..19 -> TimeOfDayFactor.EVENING_PEAK
                in 20..23, in 0..4 -> TimeOfDayFactor.NIGHT
                else -> TimeOfDayFactor.NORMAL
            },
            dayOfWeek = when {
                isHoliday -> DayOfWeekFactor.PUBLIC_HOLIDAY
                dayOfWeek in 1..5 -> DayOfWeekFactor.WEEKDAY
                else -> DayOfWeekFactor.WEEKEND
            },
            trafficCondition = when (trafficLevel.lowercase()) {
                "light" -> TrafficFactor.LIGHT
                "heavy" -> TrafficFactor.HEAVY
                "severe" -> TrafficFactor.SEVERE
                else -> TrafficFactor.NORMAL
            },
            demandLevel = when (demandLevel.lowercase()) {
                "low" -> DemandFactor.LOW
                "high" -> DemandFactor.HIGH
                "peak" -> DemandFactor.PEAK
                else -> DemandFactor.NORMAL
            },
            weatherImpact = when (weatherCondition.lowercase()) {
                "rainy", "stormy" -> 0.1
                "foggy" -> 0.15
                else -> 0.0
            }
        )
    }

    companion object {
        /**
         * Create entity from fare and factors
         */
        fun fromFareData(
            routeId: String,
            actualFare: Double,
            baseFare: Double,
            factors: FareFactors,
            timestamp: LocalDateTime = LocalDateTime.now(),
            isHoliday: Boolean = false,
            fuelPrice: Double? = null,
            passengerCount: Int = 1
        ): HistoricalFareEntity {
            return HistoricalFareEntity(
                routeId = routeId,
                actualFare = actualFare,
                baseFare = baseFare,
                timestamp = timestamp,
                dayOfWeek = timestamp.dayOfWeek.value,
                hourOfDay = timestamp.hour,
                distanceKm = factors.distance,
                trafficLevel = factors.trafficCondition.name.lowercase(),
                demandLevel = factors.demandLevel.name.lowercase(),
                weatherCondition = when {
                    factors.weatherImpact > 0.1 -> "rainy"
                    factors.weatherImpact > 0.0 -> "cloudy"
                    else -> "clear"
                },
                isHoliday = isHoliday,
                fuelPrice = fuelPrice,
                passengerCount = passengerCount
            )
        }
    }
}
