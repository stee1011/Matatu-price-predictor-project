package com.example.testapp2.data.local.dao

import androidx.room.*
import com.example.testapp2.data.local.entity.RouteEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Route operations
 */
@Dao
interface RouteDao {

    @Query("SELECT * FROM routes WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE id = :routeId")
    suspend fun getRouteById(routeId: String): RouteEntity?

    @Query("SELECT * FROM routes WHERE originId = :originId OR destinationId = :originId")
    suspend fun getRoutesFromLocation(originId: String): List<RouteEntity>

    @Query("SELECT * FROM routes WHERE destinationId = :destinationId OR originId = :destinationId")
    suspend fun getRoutesToLocation(destinationId: String): List<RouteEntity>

    @Query("""
        SELECT * FROM routes
        WHERE (originId = :originId AND destinationId = :destinationId)
        OR (originId = :destinationId AND destinationId = :originId)
        AND isActive = 1
    """)
    suspend fun getDirectRoutesBetweenLocations(
        originId: String,
        destinationId: String
    ): List<RouteEntity>

    @Query("SELECT * FROM routes WHERE routeType = :routeType AND isActive = 1")
    suspend fun getRoutesByType(routeType: String): List<RouteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: RouteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutes(routes: List<RouteEntity>)

    @Update
    suspend fun updateRoute(route: RouteEntity)

    @Query("UPDATE routes SET isActive = :isActive WHERE id = :routeId")
    suspend fun setRouteActive(routeId: String, isActive: Boolean)

    @Delete
    suspend fun deleteRoute(route: RouteEntity)

    @Query("DELETE FROM routes")
    suspend fun deleteAllRoutes()

    @Query("SELECT COUNT(*) FROM routes WHERE isActive = 1")
    suspend fun getActiveRoutesCount(): Int
}
