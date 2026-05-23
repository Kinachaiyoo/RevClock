package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.AlarmRepository

class RevAlarmApp : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: AlarmRepository

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, AppDatabase::class.java, "revalarm_database").build()
        repository = AlarmRepository(database.alarmDao())
    }
}
