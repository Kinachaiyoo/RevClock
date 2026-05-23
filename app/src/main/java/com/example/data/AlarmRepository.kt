package com.example.data

import kotlinx.coroutines.flow.Flow

class AlarmRepository(private val alarmDao: AlarmDao) {
    val allAlarms: Flow<List<AlarmEntity>> = alarmDao.getAllAlarms()

    suspend fun insert(alarm: AlarmEntity) = alarmDao.insertAlarm(alarm)
    
    suspend fun update(alarm: AlarmEntity) = alarmDao.updateAlarm(alarm)

    suspend fun deleteById(id: Int) = alarmDao.deleteAlarmById(id)
}
