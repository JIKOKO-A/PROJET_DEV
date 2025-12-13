package com.ringsizer.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [MeasurementEntity::class, GoldPriceEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun measurementDao(): MeasurementDao
    abstract fun goldPriceDao(): GoldPriceDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ring_sizer_database"
                )
                    .fallbackToDestructiveMigration() // For development - clears DB on schema change
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

