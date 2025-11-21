package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val status: TaskStatus = TaskStatus.TODO,
    val dueDate: Long? = null, // Timestamp in milliseconds
    val reminderInterval: Long? = null, // Interval in milliseconds
    val collectionId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
