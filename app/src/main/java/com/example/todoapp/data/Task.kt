package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}

enum class ReminderType {
    DAILY,
    WEEKLY,
    MONTHLY
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val status: TaskStatus = TaskStatus.TODO,
    val dueDate: Long? = null, // Timestamp in milliseconds
    val reminderType: ReminderType? = null,
    val reminderValue: Int? = null, // Day of week, day of month, or hour of day
    val imageUri: String? = null,
    val collectionId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
