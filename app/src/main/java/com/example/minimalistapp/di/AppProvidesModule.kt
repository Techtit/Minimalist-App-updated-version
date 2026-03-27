package com.example.minimalistapp.di

import android.content.Context
import androidx.room.Room
import com.example.minimalistapp.data.local.AppDatabase
import com.example.minimalistapp.data.local.FeedInsightDao
import com.example.minimalistapp.data.remote.WellnessApi
import dagger.Module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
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
    @Singleton
    fun provideWellnessApi(): WellnessApi {
        return Retrofit.Builder()
            .baseUrl(WellnessApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WellnessApi::class.java)
    }
}