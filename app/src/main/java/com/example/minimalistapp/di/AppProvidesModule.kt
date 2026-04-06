package com.example.minimalistapp.di

import android.content.Context
import androidx.room.Room
import com.example.minimalistapp.data.local.AppDatabase
import com.example.minimalistapp.data.local.FeedInsightDao
import com.example.minimalistapp.data.remote.WellnessApi
import dagger.Module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {

    @Provides
    @Singleton
    fun provideContext(
        @ApplicationContext context: Context
    ): Context = context



    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.get(context)

    @Provides
    fun provideScreenDao(db: AppDatabase) = db.screenDao()

    @Provides
    fun providePowerDao(db: AppDatabase) = db.powerDao()


    @Provides
    fun provideConfigDao(db: AppDatabase) = db.configDao()

    @Provides
    fun provideFeedInsightDao(db: AppDatabase): FeedInsightDao = db.feedInsightDao()

    @Provides
    fun provideWeatherCacheDao(db: AppDatabase): com.example.minimalistapp.data.local.WeatherCacheDao =
        db.weatherCacheDao()

    @Provides
    @Singleton
    fun provideWellnessApi(): WellnessApi {
        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }
        val contentType = "application/json".toMediaType()

        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor(okhttp3.logging.HttpLoggingInterceptor().apply {
                level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(WellnessApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(WellnessApi::class.java)
    }
}