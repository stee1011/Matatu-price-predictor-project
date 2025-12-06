
package com.example.testapp2.di

import android.content.Context
import androidx.room.Room
import com.example.testapp2.data.local.dao.HistoricalFareDao
import com.example.testapp2.data.local.dao.RouteDao
import com.example.testapp2.data.local.database.MatatuDatabase
import com.example.testapp2.data.remote.api.MatatuApiService
import com.example.testapp2.data.remote.api.MockMatatuApiService
import com.example.testapp2.data.repository.FareRepositoryImpl
import com.example.testapp2.data.repository.RoutePredictionRepositoryImpl
import com.example.testapp2.data.repository.RouteRepositoryImpl
import com.example.testapp2.domain.repository.FareRepository
import com.example.testapp2.domain.repository.RoutePredictionRepository
import com.example.testapp2.domain.repository.RouteRepository
import com.example.testapp2.domain.usecase.GetRoutesUseCase
import com.example.testapp2.domain.usecase.PredictFareUseCase
import com.example.testapp2.domain.usecase.PredictRouteUseCase
import com.example.testapp2.presentation.viewmodel.RouteViewModel

object DependencyProvider {

    private var database: MatatuDatabase? = null
    private var apiService: MatatuApiService? = null

    fun init(context: Context) {
        database = Room.databaseBuilder(
            context,
            MatatuDatabase::class.java,
            MatatuDatabase.DATABASE_NAME
        ).build()

        apiService = MockMatatuApiService()
    }

    private fun getDatabase(): MatatuDatabase {
        return database ?: throw IllegalStateException("Database not initialized. Call init() first.")
    }

    private fun getApiService(): MatatuApiService {
        return apiService ?: throw IllegalStateException("API service not initialized. Call init() first.")
    }

    fun provideRouteDao(): RouteDao = getDatabase().routeDao()

    fun provideHistoricalFareDao(): HistoricalFareDao = getDatabase().historicalFareDao()

    fun provideMatatuApiService(): MatatuApiService = getApiService()

    fun provideRouteRepository(): RouteRepository {
        return RouteRepositoryImpl(provideRouteDao(), provideMatatuApiService())
    }

    fun provideFareRepository(): FareRepository {
        return FareRepositoryImpl(provideHistoricalFareDao(), provideMatatuApiService())
    }

    fun provideRoutePredictionRepository(): RoutePredictionRepository {
        return RoutePredictionRepositoryImpl(provideMatatuApiService())
    }

    fun provideGetRoutesUseCase(): GetRoutesUseCase {
        return GetRoutesUseCase(provideRouteRepository())
    }

    fun providePredictFareUseCase(): PredictFareUseCase {
        return PredictFareUseCase(provideFareRepository())
    }

    fun providePredictRouteUseCase(): PredictRouteUseCase {
        return PredictRouteUseCase(provideRoutePredictionRepository())
    }

    fun provideRouteViewModel(): RouteViewModel {
        return RouteViewModel(
            provideGetRoutesUseCase(),
            providePredictFareUseCase(),
            providePredictRouteUseCase()
        )
    }
}
