package com.example.studyplanner.reminders

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.studyplanner.data.TaskEntity
import com.example.studyplanner.ui.DueStatus
import com.example.studyplanner.ui.dueStatusOf
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Reminders are shown at 09:00 on the day a task is due. */
const val REMINDER_HOUR = 9

/**
 * Books and cancels deadline reminders.
 *
 * TasksViewModel calls update() after every add, edit and tick, and cancel()
 * after a delete. This class decides whether a task needs a reminder and
 * talks to WorkManager. The screens never see it.
 *
 * It is built once in MainActivity and passed down through constructor
 * parameters, like the repositories (no dependency injection library).
 */
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)
    private val notifications = NotificationManagerCompat.from(context)

    /**
     * Make the task's reminder match the task as it is now.
     *
     *  - finished, no deadline, or deadline already past -> no reminder
     *  - otherwise -> one reminder at 09:00 on the due day; if that moment
     *    has already passed (due today, saved in the afternoon), it is shown
     *    straight away.
     */
    fun update(task: TaskEntity) {
        val dueDate = task.dueDate

        if (task.completed || dueDate == null || dueStatusOf(dueDate) == DueStatus.OVERDUE) {
            cancel(task.id)
            return
        }

        val delay = reminderTimeFor(dueDate) - System.currentTimeMillis()

        val request = OneTimeWorkRequestBuilder<DeadlineReminderWorker>()
            .setInitialDelay(maxOf(delay, 0L), TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    DeadlineReminderWorker.KEY_TASK_ID to task.id,
                    DeadlineReminderWorker.KEY_TITLE to task.title,
                    DeadlineReminderWorker.KEY_COURSE to task.course
                )
            )
            .build()

        // "Unique work": WorkManager keeps at most one job per name. With
        // REPLACE, booking again for the same task throws the old booking
        // away (old title, old date) and keeps only the new one.
        workManager.enqueueUniqueWork(
            workName(task.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Remove the task's reminder, if it has one: both the booking that has
     * not fired yet, and the notification if it is already showing (a task
     * due today shows it straight away, and ticking it should clear it).
     * The notification id is made the same way as in DeadlineReminderWorker.
     */
    fun cancel(taskId: String) {
        workManager.cancelUniqueWork(workName(taskId))
        notifications.cancel(taskId.hashCode())
    }

    /** One name per task, so each task has its own single reminder. */
    private fun workName(taskId: String): String = "reminder-$taskId"

    /**
     * 09:00 on the due day.
     *
     * The deadline is stored as midnight on the phone's clock (see
     * pickedDateToLocalMidnight in DueDate.kt). Setting the hour with a
     * Calendar, instead of adding 9 hours of milliseconds, stays right on the
     * days the clocks change.
     */
    private fun reminderTimeFor(dueDate: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dueDate
        calendar.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
