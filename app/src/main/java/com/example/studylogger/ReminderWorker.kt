package com.example.studylogger

import android.content.Context
import androidx.work.WorkerParameters
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val dao = StudyDatabase.getDatabase(applicationContext).studySessionDao()
        return TODO("Provide the return value")
    }
}
    fun scheduleDailyReminder(context: Context) {
        val now = Calendar.getInstance()
        val sevenPm = Calendar.getInstance()
        sevenPm.set(Calendar.HOUR_OF_DAY, 19)
        sevenPm.set(Calendar.MINUTE, 0)
        sevenPm.set(Calendar.SECOND, 0)
        if (sevenPm.before(now)) {
            sevenPm.add(Calendar.DAY_OF_MONTH, 1)
        }
        val delayMillis = sevenPm.timeInMillis - now.timeInMillis

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelDailyReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("daily_reminder")
    }
