package com.example.testapp2.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.testapp2.data.local.dao.HistoricalFareDao
import com.example.testapp2.data.local.dao.RouteDao
import com.example.testapp2.data.local.entity.HistoricalFareEntity
import com.example.testapp2.data.local.entity.RouteEntity

/**
 * Room database for the Matatu Route and Fare Predictor app
 */
@Database(
    entities = [
        RouteEntity::class,
        HistoricalFareEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MatatuDatabase : RoomDatabase() {

    abstract fun routeDao(): RouteDao
    abstract fun historicalFareDao(): HistoricalFareDao

    companion object {
        const val DATABASE_NAME = "matatu_database"
    }
}
