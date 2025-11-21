package com.example.todoapp.data

import kotlinx.coroutines.flow.Flow
import java.io.File

class DataRepository(private val todoDao: TodoDao) {

    val allTasks: Flow<List<Task>> = todoDao.getAllTasks()
    val allCollections: Flow<List<Collection>> = todoDao.getAllCollections()

    suspend fun insertTask(task: Task): Long {
        return todoDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        todoDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        todoDao.deleteTask(task)
    }

    suspend fun insertCollection(collection: Collection) {
        todoDao.insertCollection(collection)
    }

    suspend fun updateCollection(collection: Collection) {
        todoDao.updateCollection(collection)
    }

    suspend fun deleteCollection(collection: Collection) {
        todoDao.deleteCollection(collection)
    }

    suspend fun exportData(file: File) {
        val tasks = todoDao.getAllTasksList()
        val collections = todoDao.getAllCollectionsList()
        val data = "{\"tasks\":${tasks.toJson()},\"collections\":${collections.toJson()}}"
        file.writeText(data)
    }

    suspend fun importData(file: File) {
        val data = file.readText()
        val tasks = data.fromJson<List<Task>>("tasks")
        val collections = data.fromJson<List<Collection>>("collections")
        tasks?.forEach { todoDao.insertTask(it) }
        collections?.forEach { todoDao.insertCollection(it) }
    }
}
