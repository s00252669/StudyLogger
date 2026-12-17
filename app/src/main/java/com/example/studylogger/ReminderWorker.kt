package com.example.studylogger

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.WorkerParameters
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log
import androidx.core.app.NotificationCompat

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dao = StudyDatabase.getDatabase(applicationContext).studySessionDao()
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)

        val count = dao.countSessionsSince(today.timeInMillis)
        Log.d("ReminderWorker", "Sessions logged today: $count")

        if (count == 0) {
            showReminderNotification(applicationContext)
        }
        return Result.success()
    }
}

     fun showReminderNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "study_reminder",
                "Study reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, "study_reminder")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Time to study")
            .setContentText("You haven't logged a study session today.")
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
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
