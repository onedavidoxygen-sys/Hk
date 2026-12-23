package com.example.data

import kotlinx.coroutines.flow.Flow

class ClockRepository(
    private val alarmDao: AlarmDao,
    private val worldCityDao: WorldCityDao
) {
    val alarms: Flow<List<AlarmEntity>> = alarmDao.getAllAlarms()
    val cities: Flow<List<WorldCityEntity>> = worldCityDao.getAllCities()

    suspend fun seedDefaultsIfEmpty() {
        if (worldCityDao.count() == 0) {
            worldCityDao.insertAll(WorldCityCatalog.defaultCities)
        }
        if (alarmDao.count() == 0) {
            alarmDao.insertAll(
                listOf(
                    AlarmEntity(
                        hour = 6,
                        minute = 30,
                        label = "Wake Up",
                        isEnabled = true,
                        repeatDaysMask = AlarmEntity.WEEKDAYS_MASK
                    ),
                    AlarmEntity(
                        hour = 9,
                        minute = 0,
                        label = "Standup Meeting",
                        isEnabled = false,
                        repeatDaysMask = AlarmEntity.WEEKDAYS_MASK
                    )
                )
            )
        }
    }

    suspend fun saveAlarm(alarm: AlarmEntity) {
        if (alarm.id == 0) {
            alarmDao.insertAlarm(alarm)
        } else {
            alarmDao.updateAlarm(alarm)
        }
    }

    suspend fun toggleAlarm(id: Int, enabled: Boolean) {
        alarmDao.setAlarmEnabled(id, enabled)
    }

    suspend fun deleteAlarm(alarm: AlarmEntity) {
        alarmDao.deleteAlarm(alarm)
    }

    suspend fun addCity(option: CityOption) {
        val nextOrder = (worldCityDao.maxDisplayOrder() ?: -1) + 1
        worldCityDao.insertCity(
            WorldCityEntity(
                zoneId = option.zoneId,
                cityName = option.cityName,
                displayOrder = nextOrder
            )
        )
    }

    suspend fun removeCity(zoneId: String) {
        worldCityDao.deleteByZoneId(zoneId)
    }
}
