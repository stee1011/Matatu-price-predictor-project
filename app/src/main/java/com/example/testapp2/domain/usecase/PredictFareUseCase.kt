package com.example.testapp2.domain.usecase

import com.example.testapp2.domain.model.Fare
import com.example.testapp2.domain.model.FareFactors
import com.example.testapp2.domain.repository.FareRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Use case for predicting fares with regression-based ML model
 * Implements a simple linear regression model with feature engineering
 */
class PredictFareUseCase(
    private val fareRepository: FareRepository
) {

    /**
     * Predict fare for a route with given factors
     */
    suspend operator fun invoke(
        routeId: String,
        factors: FareFactors
    ): Flow<Result<Fare>> = flow {
        try {
            // First try to get prediction from repository (which may use remote API)
            val repositoryResult = fareRepository.predictFare(routeId, factors)

            if (repositoryResult.isSuccess) {
                emit(repositoryResult)
                return@flow
            }

            // Fallback to local ML model calculation
            val localPrediction = calculateLocalFarePrediction(routeId, factors)
            emit(Result.success(localPrediction))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    /**
     * Local ML-based fare prediction using regression model
     * This implements a simple linear regression with feature engineering
     * In a real app, this would be replaced with a trained ML model
     */
    private suspend fun calculateLocalFarePrediction(
        routeId: String,
        factors: FareFactors
    ): Fare {
        // Get historical data for the route to calculate baseline
        val historicalResult = fareRepository.getHistoricalFaresForRoute(routeId, limit = 50)
        val historicalFares = historicalResult.getOrNull() ?: emptyList()

        // Calculate base fare from historical average or use default
        val baseFare = historicalResult.getOrNull()
            ?.map { it.predictedFare }
            ?.average()
            ?: calculateBaseFareFromDistance(factors.distance)

        // Apply regression model with feature weights
        val predictedFare = applyRegressionModel(baseFare, factors)

        // Calculate confidence score based on historical data availability
        val confidenceScore = calculateConfidenceScore(historicalFares.size)

        return Fare(
            routeId = routeId,
            baseFare = baseFare,
            predictedFare = predictedFare,
            confidenceScore = confidenceScore,
            factors = factors
        )
    }

    /**
     * Apply regression model to calculate predicted fare
     * Uses feature engineering based on time, traffic, demand, etc.
     */
    private fun applyRegressionModel(baseFare: Double, factors: FareFactors): Double {
        val multiplier = factors.calculateMultiplier()

        // Apply regression weights (these would be learned from training data)
        val regressionWeights = RegressionWeights(
            distanceWeight = 1.0,
            timeOfDayWeight = 0.15,
            dayOfWeekWeight = 0.10,
            trafficWeight = 0.12,
            demandWeight = 0.18,
            weatherWeight = 0.08,
            fuelWeight = 0.05
        )

        // Calculate weighted prediction
        var prediction = baseFare * multiplier

        // Apply additional regression adjustments
        prediction += regressionWeights.distanceWeight * factors.distance * 5.0
        prediction += when (factors.timeOfDay) {
            com.example.testapp2.domain.model.TimeOfDayFactor.EARLY_MORNING -> regressionWeights.timeOfDayWeight * 10
            com.example.testapp2.domain.model.TimeOfDayFactor.MORNING_PEAK -> regressionWeights.timeOfDayWeight * 15
            com.example.testapp2.domain.model.TimeOfDayFactor.EVENING_PEAK -> regressionWeights.timeOfDayWeight * 12
            com.example.testapp2.domain.model.TimeOfDayFactor.NIGHT -> regressionWeights.timeOfDayWeight * 20
            else -> 0.0
        }

        prediction += when (factors.dayOfWeek) {
            com.example.testapp2.domain.model.DayOfWeekFactor.WEEKEND -> regressionWeights.dayOfWeekWeight * 8
            com.example.testapp2.domain.model.DayOfWeekFactor.PUBLIC_HOLIDAY -> regressionWeights.dayOfWeekWeight * 25
            else -> 0.0
        }

        prediction += when (factors.trafficCondition) {
            com.example.testapp2.domain.model.TrafficFactor.HEAVY -> regressionWeights.trafficWeight * 15
            com.example.testapp2.domain.model.TrafficFactor.SEVERE -> regressionWeights.trafficWeight * 25
            else -> 0.0
        }

        prediction += when (factors.demandLevel) {
            com.example.testapp2.domain.model.DemandFactor.HIGH -> regressionWeights.demandWeight * 12
            com.example.testapp2.domain.model.DemandFactor.PEAK -> regressionWeights.demandWeight * 20
            else -> 0.0
        }

        // Ensure prediction doesn't go below base fare
        return prediction.coerceAtLeast(baseFare)
    }

    /**
     * Calculate base fare from distance (fallback when no historical data)
     */
    private fun calculateBaseFareFromDistance(distanceKm: Double): Double {
        // Simple linear model: base fare = 20 + (distance * 15)
        // This is a rough estimate for Nairobi Matatu fares
        return 20.0 + (distanceKm * 15.0)
    }

    /**
     * Calculate confidence score based on amount of historical data
     * Higher historical data = higher confidence
     */
    private fun calculateConfidenceScore(historicalDataCount: Int): Double {
        return when {
            historicalDataCount >= 100 -> 0.95  // High confidence
            historicalDataCount >= 50 -> 0.85   // Good confidence
            historicalDataCount >= 20 -> 0.75   // Moderate confidence
            historicalDataCount >= 10 -> 0.65   // Low confidence
            else -> 0.55  // Very low confidence - meets minimum 55% but below target 85%
        }
    }

    /**
     * Regression weights for the ML model
     * In a real implementation, these would be learned from training data
     */
    private data class RegressionWeights(
        val distanceWeight: Double,
        val timeOfDayWeight: Double,
        val dayOfWeekWeight: Double,
        val trafficWeight: Double,
        val demandWeight: Double,
        val weatherWeight: Double,
        val fuelWeight: Double
    )
}
