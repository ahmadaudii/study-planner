package com.example.studyplanner.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.studyplanner.MainActivity

/**
 * The small job that shows one reminder.
 *
 * WorkManager runs it at the time ReminderScheduler asked for, even if the
 * app is closed or the phone was restarted in between. That is why reminders
 * use WorkManager and not a coroutine: a coroutine in viewModelScope stops
 * when the screen goes away (ViewModel deck, slide "A coroutine belongs to an
 * owner": work that "should outlive a screen" belongs to WorkManager).
 *
 * A Worker has one function to write, doWork(). It runs on a background
 * thread and answers Result.success() when it is finished.
 */
class DeadlineReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        // The task's details were copied into the request when it was booked
        // (see ReminderScheduler). inputData is that small bundle of values.
        val taskId = inputData.getString(KEY_TASK_ID) ?: return Result.success()
        val title = inputData.getString(KEY_TITLE) ?: "A task"
        val course = inputData.getString(KEY_COURSE) ?: ""

        // From Android 13 the user may have refused notifications. Then there
        // is nothing to show, and the job simply ends.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        // Tapping the notification opens the app. We use the very Intent the
        // launcher uses when the app icon is tapped. If the app is already
        // open in the background, Android brings that copy to the front
        // instead of starting a second one on top of it.
        val launchIntent = applicationContext.packageManager
            .getLaunchIntentForPackage(applicationContext.packageName)
            ?: Intent(applicationContext, MainActivity::class.java)

        // A PendingIntent is an Intent (Intro to Android deck) that the system
        // may use later on our behalf. FLAG_IMMUTABLE: nobody may change it.
        val openApp = PendingIntent.getActivity(
            applicationContext,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)  // a built-in Android icon
            .setContentTitle("Due today: $title")
            .setContentText(course)
            .setContentIntent(openApp)
            .setAutoCancel(true)                                  // disappears once tapped
            .build()

        // One notification per task: the id is made from the task's id, so a
        // second reminder for the same task replaces the first one.
        NotificationManagerCompat.from(applicationContext)
            .notify(taskId.hashCode(), notification)

        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "taskId"
        const val KEY_TITLE = "title"
        const val KEY_COURSE = "course"
    }
}
