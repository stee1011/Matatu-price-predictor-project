package com.example.testapp2.di

import android.content.Context
import androidx.room.Room
import com.example.testapp2.data.local.dao.HistoricalFareDao
import com.example.testapp2.data.local.dao.RouteDao
import com.example.testapp2.data.local.database.MatatuDatabase

object DatabaseModule {

    fun provideMatatuDatabase(
        context: Context
    ): MatatuDatabase {
        return Room.databaseBuilder(
            context,
            MatatuDatabase::class.java,
            MatatuDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    fun provideRouteDao(database: MatatuDatabase): RouteDao {
        return database.routeDao()
    }

    fun provideHistoricalFareDao(database: MatatuDatabase): HistoricalFareDao {
        return database.historicalFareDao()
    }
}
