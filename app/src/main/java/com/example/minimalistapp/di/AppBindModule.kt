package com.example.minimalistapp.di

import com.example.minimalistapp.data.repository.AppRepositoryImpl
import com.example.minimalistapp.domain.repository.AppRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import com.example.minimalistapp.data.repository.WellnessRepositoryImpl
import com.example.minimalistapp.domain.repository.WellnessRepository
import com.example.minimalistapp.data.repository.WeatherRepositoryImpl as WeatherRepoImpl
import com.example.minimalistapp.domain.repository.WeatherRepository as WeatherRepo
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindModule {

    @Binds
    abstract fun bindAppRepository(
        impl: AppRepositoryImpl
    ): AppRepository

    @Binds
    abstract fun bindWellnessRepository(
        impl: WellnessRepositoryImpl
    ): WellnessRepository

    @Binds
    abstract fun bindWeatherRepository(
        impl: WeatherRepoImpl
    ): WeatherRepo
}