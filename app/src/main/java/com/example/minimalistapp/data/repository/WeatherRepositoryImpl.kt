package com.example.minimalistapp.data.repository

import com.example.minimalistapp.data.local.WeatherCacheDao
import com.example.minimalistapp.data.local.WeatherCacheEntity
import com.example.minimalistapp.data.remote.WeatherService
import com.example.minimalistapp.domain.repository.WeatherRepository
import com.example.minimalistapp.presentation.weather.WeatherUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val weatherService: WeatherService,
    private val weatherCacheDao: WeatherCacheDao
) : WeatherRepository {

    override fun getWeather(lat: Double, lon: Double): Flow<WeatherUiState> = flow {
        emit(WeatherUiState.Loading)

        val cached = weatherCacheDao.get()
        val now = System.currentTimeMillis()
        val threeHoursMs = 3 * 60 * 60 * 1000L

        if (cached != null && (now - cached.timestamp) < threeHoursMs) {
            emit(
                WeatherUiState.Success(
                    city = cached.city,
                    temp = cached.temp,
                    condition = cached.condition,
                    icon = cached.icon
                )
            )
            return@flow
        }

        try {
            val response = weatherService.getCurrentWeather(lat = lat, lon = lon)
            val condition = response.weather.firstOrNull()
            val entity = WeatherCacheEntity(
                city = response.name,
                temp = response.main.temp,
                condition = condition?.main ?: "Unknown",
                icon = condition?.icon ?: "01d",
                timestamp = now
            )
            weatherCacheDao.upsert(entity)
            emit(
                WeatherUiState.Success(
                    city = entity.city,
                    temp = entity.temp,
                    condition = entity.condition,
                    icon = entity.icon
                )
            )
        } catch (e: Exception) {
            if (cached != null) {
                emit(
                    WeatherUiState.Success(
                        city = cached.city,
                        temp = cached.temp,
                        condition = cached.condition,
                        icon = cached.icon
                    )
                )
            } else {
                emit(WeatherUiState.Error(e.message ?: "Failed to fetch weather"))
            }
        }
    }
}
