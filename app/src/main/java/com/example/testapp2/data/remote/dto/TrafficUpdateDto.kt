package com.example.testapp2.data.remote.dto

import com.example.testapp2.domain.model.TrafficEvent
import com.example.testapp2.domain.model.TrafficEventType

/**
 * DTO for Traffic Update API responses
 */
data class TrafficUpdateDto(
    val id: String,
    val type: String,
    val location: LocationDto,
    val impact: Double,
    val description: String,
    val severity: String = "MODERATE",
    val estimatedDuration: Int? = null, // minutes
    val timestamp: String? = null,
    val affectedRoutes: List<String> = emptyList()
) {
    /**
     * Convert DTO to domain model
     */
    fun toDomain(): TrafficEvent {
        return TrafficEvent(
            type = parseTrafficEventType(type),
            location = location.toDomain(),
            impact = impact,
            description = description
        )
    }

    private fun parseTrafficEventType(value: String): TrafficEventType {
        return try {
            TrafficEventType.valueOf(value.uppercase())
        } catch (e: IllegalArgumentException) {
            TrafficEventType.OTHER
        }
    }
}

data class TrafficSummaryDto(
    val overallLevel: String,
    val incidents: List<TrafficUpdateDto>,
    val lastUpdated: String,
    val nextUpdateIn: Int // minutes
)
