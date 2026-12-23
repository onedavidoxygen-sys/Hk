package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour ASC, minute ASC, id ASC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(alarms: List<AlarmEntity>)

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)

    @Query("UPDATE alarms SET isEnabled = :enabled WHERE id = :id")
    suspend fun setAlarmEnabled(id: Int, enabled: Boolean)

    @Query("SELECT COUNT(*) FROM alarms")
    suspend fun count(): Int
}

@Dao
interface WorldCityDao {
    @Query("SELECT * FROM world_cities ORDER BY displayOrder ASC, cityName ASC")
    fun getAllCities(): Flow<List<WorldCityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: WorldCityEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(cities: List<WorldCityEntity>)

    @Query("DELETE FROM world_cities WHERE zoneId = :zoneId")
    suspend fun deleteByZoneId(zoneId: String)

    @Query("SELECT MAX(displayOrder) FROM world_cities")
    suspend fun maxDisplayOrder(): Int?

    @Query("SELECT COUNT(*) FROM world_cities")
    suspend fun count(): Int
}
