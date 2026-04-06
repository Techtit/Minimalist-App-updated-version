package com.example.minimalistapp.domain.repository

import com.example.minimalistapp.presentation.weather.WeatherUiState
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun getWeather(lat: Double, lon: Double): Flow<WeatherUiState>
}
