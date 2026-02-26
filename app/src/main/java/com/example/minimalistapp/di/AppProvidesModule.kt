package com.example.minimalistapp.di

import android.content.Context
import androidx.room.Room
import com.example.minimalistapp.data.local.AppDatabase
import dagger.Module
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

}