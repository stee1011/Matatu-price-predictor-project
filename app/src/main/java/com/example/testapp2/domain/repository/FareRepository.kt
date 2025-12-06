package com.example.testapp2.domain.repository

import com.example.testapp2.domain.model.Fare
import com.example.testapp2.domain.model.FareFactors

/**
 * Repository interface for fare prediction operations
 */
interface FareRepository {

    /**
     * Predict fare for a specific route with given factors
     */
    suspend fun predictFare(
        routeId: String,
        factors: FareFactors
    ): Result<Fare>

    /**
     * Get historical fare data for a route
     */
    suspend fun getHistoricalFaresForRoute(
        routeId: String,
        limit: Int = 100
    ): Result<List<Fare>>

    /**
     * Get average fare for a route over the last 30 days
     */
    suspend fun getAverageFareForRoute(routeId: String): Result<Double?>

    /**
     * Record a new fare transaction for model training
     */
    suspend fun recordFareTransaction(
        routeId: String,
        actualFare: Double,
        factors: FareFactors
    ): Result<Unit>

    /**
     * Get fare statistics for a route
     */
    suspend fun getFareStatistics(routeId: String): Result<FareStatistics>

    /**
     * Refresh fare prediction model with latest data
     */
    suspend fun refreshFareModel(): Result<Unit>
}

/**
 * Data class for fare statistics
 */
data class FareStatistics(
    val routeId: String,
    val averageFare: Double,
    val minFare: Double,
    val maxFare: Double,
    val sampleCount: Int,
    val confidenceScore: Double
)
