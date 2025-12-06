
package com.example.testapp2.data.repository

import com.example.testapp2.data.local.dao.HistoricalFareDao
import com.example.testapp2.data.local.entity.HistoricalFareEntity
import com.example.testapp2.data.remote.api.MatatuApiService
import com.example.testapp2.domain.model.Fare
import com.example.testapp2.domain.model.FareFactors
import com.example.testapp2.domain.repository.FareRepository
import com.example.testapp2.domain.repository.FareStatistics
import java.time.LocalDateTime

class FareRepositoryImpl(
    private val historicalFareDao: HistoricalFareDao,
    private val apiService: MatatuApiService
) : FareRepository {

    override suspend fun predictFare(
        routeId: String,
        factors: FareFactors
    ): Result<Fare> {
        // Simplified implementation - would use ML model in real app
        return Result.success(
            Fare(
                routeId = routeId,
                baseFare = 50.0,
                predictedFare = 65.0,
                confidenceScore = 0.85,
                factors = factors
            )
        )
    }

    override suspend fun getHistoricalFaresForRoute(
        routeId: String,
        limit: Int
    ): Result<List<Fare>> {
        return try {
            val entities = historicalFareDao.getHistoricalFaresForRoute(routeId)
            val fares = entities.map { entity ->
                Fare(
                    routeId = entity.routeId,
                    baseFare = entity.baseFare,
                    predictedFare = entity.actualFare,
                    confidenceScore = 0.85,
                    timestamp = entity.timestamp,
                    factors = entity.toFareFactors()
                )
            }
            Result.success(fares)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAverageFareForRoute(routeId: String): Result<Double?> {
        return try {
            val average = historicalFareDao.getAverageFareLast30Days(routeId)
            Result.success(average)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recordFareTransaction(
        routeId: String,
        actualFare: Double,
        factors: FareFactors
    ): Result<Unit> {
        return try {
            val entity = HistoricalFareEntity.fromFareData(
                routeId = routeId,
                actualFare = actualFare,
                baseFare = factors.distance * 15.0, // Simple calculation
                factors = factors
            )
            historicalFareDao.insertHistoricalFare(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFareStatistics(routeId: String): Result<FareStatistics> {
        return try {
            val stats = historicalFareDao.getFareStatisticsForRoute(routeId)
            if (stats != null) {
                Result.success(
                    FareStatistics(
                        routeId = stats.routeId,
                        averageFare = stats.averageFare,
                        minFare = stats.minFare,
                        maxFare = stats.maxFare,
                        sampleCount = stats.sampleCount.toInt(),
                        confidenceScore = 0.85
                    )
                )
            } else {
                Result.failure(Exception("No statistics available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshFareModel(): Result<Unit> {
        // Simplified - would retrain ML model in real implementation
        return Result.success(Unit)
    }
}
