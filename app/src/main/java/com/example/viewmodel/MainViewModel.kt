package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlarmEntity
import com.example.data.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AlarmRepository) : ViewModel() {
    val alarms: StateFlow<List<AlarmEntity>> = repository.allAlarms
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addAlarm(hour: Int, minute: Int, soundName: String, themeColor: String) {
        viewModelScope.launch {
            repository.insert(AlarmEntity(hour = hour, minute = minute, soundName = soundName, themeColor = themeColor))
        }
    }

    fun toggleAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.update(alarm.copy(isActive = !alarm.isActive))
        }
    }

    fun deleteAlarm(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}
