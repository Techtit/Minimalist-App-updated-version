package com.example.minimalistapp.presentation.weather

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val city: String,
        val temp: Double,
        val condition: String,
        val icon: String
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}
