package com.example.testapp2.data.local.dao

import androidx.room.*
import com.example.testapp2.data.local.entity.HistoricalFareEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Historical Fare operations
 */
@Dao
interface HistoricalFareDao {

    @Query("SELECT * FROM historical_fares ORDER BY timestamp DESC")
    fun getAllHistoricalFares(): Flow<List<HistoricalFareEntity>>

    @Query("SELECT * FROM historical_fares WHERE routeId = :routeId ORDER BY timestamp DESC")
    suspend fun getHistoricalFaresForRoute(routeId: String): List<HistoricalFareEntity>

    @Query("""
        SELECT * FROM historical_fares
        WHERE routeId = :routeId
        AND hourOfDay BETWEEN :startHour AND :endHour
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getHistoricalFaresForRouteAndTime(
        routeId: String,
        startHour: Int,
        endHour: Int,
        limit: Int = 100
    ): List<HistoricalFareEntity>

    @Query("""
        SELECT * FROM historical_fares
        WHERE routeId = :routeId
        AND dayOfWeek = :dayOfWeek
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getHistoricalFaresForRouteAndDay(
        routeId: String,
        dayOfWeek: Int,
        limit: Int = 50
    ): List<HistoricalFareEntity>

    @Query("""
        SELECT AVG(actualFare) FROM historical_fares
        WHERE routeId = :routeId
        AND timestamp >= datetime('now', '-30 days')
    """)
    suspend fun getAverageFareLast30Days(routeId: String): Double?

    @Query("""
        SELECT AVG(actualFare) FROM historical_fares
        WHERE routeId = :routeId
        AND hourOfDay BETWEEN :startHour AND :endHour
        AND dayOfWeek BETWEEN 1 AND 5
        AND timestamp >= datetime('now', '-90 days')
    """)
    suspend fun getAverageFareForTimeRange(
        routeId: String,
        startHour: Int,
        endHour: Int
    ): Double?

    @Query("""
        SELECT COUNT(*) FROM historical_fares
        WHERE routeId = :routeId
        AND timestamp >= datetime('now', '-7 days')
    """)
    suspend fun getRecentFareCountForRoute(routeId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoricalFare(fare: HistoricalFareEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoricalFares(fares: List<HistoricalFareEntity>): List<Long>

    @Delete
    suspend fun deleteHistoricalFare(fare: HistoricalFareEntity)

    @Query("DELETE FROM historical_fares WHERE timestamp < datetime('now', '-365 days')")
    suspend fun deleteOldFares(): Int

    @Query("SELECT COUNT(*) FROM historical_fares")
    suspend fun getTotalFareCount(): Int

    @Query("""
        SELECT routeId, AVG(actualFare) as avgFare, COUNT(*) as count
        FROM historical_fares
        WHERE timestamp >= datetime('now', '-30 days')
        GROUP BY routeId
        HAVING count >= 10
        ORDER BY avgFare DESC
    """)
    suspend fun getRouteFareStatistics(): List<RouteFareStats>

    @Query("""
        SELECT routeId,
               AVG(actualFare) as averageFare,
               MIN(actualFare) as minFare,
               MAX(actualFare) as maxFare,
               COUNT(*) as sampleCount
        FROM historical_fares
        WHERE routeId = :routeId
        AND timestamp >= datetime('now', '-90 days')
    """)
    suspend fun getFareStatisticsForRoute(routeId: String): FareStatistics?
}

/**
 * Data class for route fare statistics
 */
data class RouteFareStats(
    val routeId: String,
    val avgFare: Double,
    val count: Int
)

/**
 * Data class for detailed fare statistics
 */
data class FareStatistics(
    val routeId: String,
    val averageFare: Double,
    val minFare: Double,
    val maxFare: Double,
    val sampleCount: Int
)
