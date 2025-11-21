package com.example.todoapp.logic

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class NotificationScheduler(private val context: Context) {

    fun scheduleNotification(taskId: Long, title: String, summary: String, dueTimestamp: Long) {
        val currentTime = System.currentTimeMillis()
        val delay = dueTimestamp - currentTime - (3 * 60 * 60 * 1000) // 3 hours before

        if (delay > 0) {
            val data = Data.Builder()
                .putString("taskTitle", title)
                .putString("taskSummary", summary)
                .putLong("taskId", taskId)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("task_$taskId")
                .build()

            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }

    fun cancelNotification(taskId: Long) {
        WorkManager.getInstance(context).cancelAllWorkByTag("task_$taskId")
    }
}
