package com.example.studyplanner.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * The id of the notification channel used for deadline reminders.
 *
 * A channel is a category of notifications that the user can switch on or
 * off in the phone's settings ("Deadline reminders" under the app's
 * notification settings). Every notification must belong to one.
 */
const val REMINDER_CHANNEL_ID = "deadline_reminders"

/**
 * Create the "Deadline reminders" channel. MainActivity calls this at start.
 *
 * Channels exist only from Android 8 (API 26). Our minSdk is 24, so on
 * Android 7 there is nothing to create, and the version check skips it.
 * Creating a channel that already exists does nothing, so calling this on
 * every start is safe.
 */
fun createReminderChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "Deadline reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        channel.description = "A reminder on the morning a task is due"

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
