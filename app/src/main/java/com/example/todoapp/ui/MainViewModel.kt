package com.example.todoapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.data.Collection
import com.example.todoapp.data.DataRepository
import com.example.todoapp.data.ReminderType
import com.example.todoapp.data.Task
import com.example.todoapp.logic.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DataRepository
    private val notificationScheduler: NotificationScheduler

    val allTasks: StateFlow<List<Task>>
        get() = _allTasks

    private val _allTasks = MutableStateFlow<List<Task>>(emptyList())

    val allCollections: StateFlow<List<Collection>>
        get() = _allCollections

    private val _allCollections = MutableStateFlow<List<Collection>>(emptyList())

    private val _selectedCollectionId = MutableStateFlow<Long?>(null)
    val selectedCollectionId: StateFlow<Long?> = _selectedCollectionId.asStateFlow()

    private val _darkTheme = MutableStateFlow(true)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).todoDao()
        repository = DataRepository(dao)
        notificationScheduler = NotificationScheduler(application)

        viewModelScope.launch {
            repository.allTasks.collect {
                _allTasks.value = it
            }
        }

        viewModelScope.launch {
            repository.allCollections.collect {
                _allCollections.value = it
            }
        }
    }

    fun selectCollection(collectionId: Long?) {
        _selectedCollectionId.value = collectionId
    }

    fun setDarkTheme(isDark: Boolean) {
        _darkTheme.value = isDark
    }

    fun addTask(
        title: String, 
        summary: String, 
        dueDate: Long?, 
        reminderType: ReminderType?, 
        reminderValue: Int?, 
        imageUri: String?, 
        collectionId: Long?
    ) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                summary = summary,
                dueDate = dueDate,
                reminderType = reminderType,
                reminderValue = reminderValue,
                imageUri = imageUri,
                collectionId = collectionId
            )
            val id = repository.insertTask(task)
            scheduleNotification(id, title, summary, dueDate, reminderType, reminderValue)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
            scheduleNotification(task.id, task.title, task.summary, task.dueDate, task.reminderType, task.reminderValue)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
            notificationScheduler.cancelNotification(task.id)
        }
    }

    fun addCollection(name: String, color: Int) {
        viewModelScope.launch {
            repository.insertCollection(Collection(name = name, color = color))
        }
    }

    fun updateCollection(collection: Collection) {
        viewModelScope.launch {
            repository.updateCollection(collection)
        }
    }

    fun deleteCollection(collection: Collection) {
        viewModelScope.launch {
            repository.deleteCollection(collection)
        }
    }

    fun exportData(file: File) {
        viewModelScope.launch {
            repository.exportData(file)
        }
    }

    fun importData(file: File) {
        viewModelScope.launch {
            repository.importData(file)
        }
    }

    private fun scheduleNotification(id: Long, title: String, summary: String, dueDate: Long?, reminderType: ReminderType?, reminderValue: Int?) {
        notificationScheduler.cancelNotification(id)
        if (dueDate != null) {
            notificationScheduler.scheduleNotification(id, title, summary, dueDate)
        } else if (reminderType != null && reminderValue != null) {
            notificationScheduler.scheduleRepeatingNotification(id, title, summary, reminderType, reminderValue)
        }
    }
}
