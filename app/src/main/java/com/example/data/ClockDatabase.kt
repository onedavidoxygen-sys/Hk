package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AlarmEntity::class, WorldCityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ClockDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun worldCityDao(): WorldCityDao

    companion object {
        @Volatile
        private var instance: ClockDatabase? = null

        fun getInstance(context: Context): ClockDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClockDatabase::class.java,
                    "clock_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
