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

/** How much of the title and course a reminder carries (see buildRequest). */
private const val MAX_TEXT_IN_REMINDER = 200

/**
 * Books and cancels deadline reminders.
 *
 * TasksViewModel calls update() after every add, edit and tick, cancel()
 * after a delete, and bookIfMissing() for every task when the app opens.
 * This class decides whether a task needs a reminder and talks to
 * WorkManager. The screens never see it.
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
        val delay = delayUntilReminder(task)

        if (delay == null) {
            cancel(task.id)
            return
        }

        // "Unique work": WorkManager keeps at most one job per name. With
        // REPLACE, booking again for the same task throws the old booking
        // away (old title, old date) and keeps only the new one.
        workManager.enqueueUniqueWork(
            workName(task.id),
            ExistingWorkPolicy.REPLACE,
            buildRequest(task, maxOf(delay, 0L))
        )
    }

    /**
     * Book the task's reminder only if it has none yet. Called for every task
     * when the app opens (TasksViewModel), so that tasks saved before
     * reminders existed get one too.
     *
     * Two differences from update():
     *  - KEEP instead of REPLACE: if a booking is already waiting, it is left
     *    alone, so opening the app many times never changes or doubles it.
     *  - a reminder whose 09:00 has already passed is skipped. Otherwise every
     *    app start after 09:00 would show today's reminders again.
     */
    fun bookIfMissing(task: TaskEntity) {
        val delay = delayUntilReminder(task) ?: return
        if (delay <= 0L) return

        workManager.enqueueUniqueWork(
            workName(task.id),
            ExistingWorkPolicy.KEEP,
            buildRequest(task, delay)
        )
    }

    /**
     * How long until the task's reminder, in milliseconds, or null when the
     * task needs no reminder (finished, no deadline, or deadline already
     * past). The result is negative when 09:00 on the due day has passed.
     */
    private fun delayUntilReminder(task: TaskEntity): Long? {
        val dueDate = task.dueDate ?: return null
        if (task.completed || dueStatusOf(dueDate) == DueStatus.OVERDUE) return null
        return reminderTimeFor(dueDate) - System.currentTimeMillis()
    }

    /**
     * The job description: which Worker, when, and the task's details.
     *
     * WorkManager refuses to store more than about 10 KB of data with a job
     * and throws an exception instead. The title and course have no length
     * limit, so only their first MAX_TEXT_IN_REMINDER characters are copied:
     * plenty for a notification, and a huge title can never crash the app.
     */
    private fun buildRequest(task: TaskEntity, delay: Long) =
        OneTimeWorkRequestBuilder<DeadlineReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    DeadlineReminderWorker.KEY_TASK_ID to task.id,
                    DeadlineReminderWorker.KEY_TITLE to task.title.take(MAX_TEXT_IN_REMINDER),
                    DeadlineReminderWorker.KEY_COURSE to task.course.take(MAX_TEXT_IN_REMINDER)
                )
            )
            .build()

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
