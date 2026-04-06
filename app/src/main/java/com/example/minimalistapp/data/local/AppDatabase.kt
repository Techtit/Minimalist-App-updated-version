package com.example.minimalistapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.minimalistapp.util.ConfigDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ScreenEventEntity::class,
        PowerEventEntity::class,
        ConfigEntity::class,
        FeedInsightEntity::class,
        WeatherCacheEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun screenDao(): ScreenEventDao
    abstract fun powerDao(): PowerEventDao
    abstract fun configDao(): ConfigDao
    abstract fun feedInsightDao(): FeedInsightDao
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null


        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: create(context).also { INSTANCE = it }
            }
        }

        private fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "app_db"
            )
                .fallbackToDestructiveMigration()
                .addCallback(seedCallback)
                .build()
        }

        private val seedCallback = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)

                // INSTANCE is now guaranteed to exist
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        database.configDao().insert(ConfigDefaults.DEFAULT)
                    }
                }
            }
        }
    }
}
