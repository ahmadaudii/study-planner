package com.example.studyplanner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studyplanner.data.TaskEntity
import com.example.studyplanner.data.TaskRepository
import com.example.studyplanner.reminders.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Owns the screen state and coordinates the work
 * (ViewModel/MVVM deck, slides "The ViewModel exposes state" and
 * "Events travel upward").
 *
 * Both screens (the list and the Edit screen) share this one ViewModel,
 * because both show the same tasks.
 *
 * The UI reads uiState and calls addTask / toggle / updateTask / deleteTask.
 * It never writes state directly and never touches the repository.
 *
 * After each change it also keeps the task's deadline reminder in step
 * (ReminderScheduler): save the task first, then book or cancel its
 * reminder. "Coordinates the work" means exactly this: the ViewModel decides
 * the order, the repository and the scheduler each do one job.
 */
class TasksViewModel(
    private val repository: TaskRepository,
    private val reminders: ReminderScheduler
) : ViewModel() {

    /**
     * The repository's Flow becomes screen state.
     *
     * stateIn keeps one shared value for the screen, starts collecting while
     * somebody is subscribed, waits 5 seconds before stopping (so a rotation
     * does not restart the query), and shows Loading until the first list
     * arrives.
     */
    val uiState: StateFlow<TasksUiState> = repository.tasks
        .map { tasks -> TasksUiState.Content(tasks) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            TasksUiState.Loading
        )

    /**
     * When the list screen is created, give every task its reminder if it
     * has none yet.
     *
     * Tasks saved before reminders existed (feature 5) would otherwise never
     * remind. first() waits for the first list the database sends (Room's
     * Flow, Storage and Persistence deck) and then stops listening, like
     * LINQ's First() in C#. The work runs in viewModelScope.launch (ViewModel
     * + Coroutines deck), so it never blocks the screen.
     *
     * It runs each time this ViewModel is created: when the app opens, but
     * not after a rotation (the ViewModel survives it). Running it again is
     * harmless: bookIfMissing never changes an existing booking and never
     * shows a notification by itself.
     *
     * launch returns a Job, a handle on the running work (like a Task in C#).
     * We keep it so tick, edit and delete can wait for it, see below.
     */
    private val startupBooking = viewModelScope.launch {
        val tasks = repository.tasks.first()
        for (task in tasks) {
            reminders.bookIfMissing(task)
        }
    }

    /** Create a task. Called when the user presses Add. */
    fun addTask(title: String, course: String, dueDate: Long?) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val task = TaskEntity(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            course = cleanCourse(course),
            dueDate = dueDate
        )

        viewModelScope.launch {
            repository.save(task)
            reminders.update(task)
        }
    }

    /**
     * Save the changes made on the Edit screen.
     *
     * The same rules as addTask apply, so a task can never be edited into a
     * state it could not have been created in: an empty title is refused and
     * an empty course becomes "No course".
     *
     * copy() makes a new TaskEntity with only these three values changed
     * (Compose lists deck, slide "copy() supports an updated version"). The id
     * and the completed flag are carried over untouched, so the database
     * replaces the same row and a ticked task stays ticked.
     *
     * The empty-title check here and the Save button's `enabled` rule in
     * EditTaskScreen must stay the same. If they ever differed, the button
     * could allow a save that this function quietly refuses.
     */
    fun updateTask(task: TaskEntity, title: String, course: String, dueDate: Long?) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val updated = task.copy(
            title = cleanTitle,
            course = cleanCourse(course),
            dueDate = dueDate
        )

        viewModelScope.launch {
            // Wait until the start-up booking above has finished (like
            // `await` on a Task in C#). Otherwise, in the split second after
            // the app opens, it could book a reminder from the old list
            // after this change had cancelled it.
            startupBooking.join()
            repository.save(updated)
            // Re-book with the new title and date, or cancel if the deadline
            // was cleared.
            reminders.update(updated)
        }
    }

    /** Remove a task for good. The list redraws when the database re-emits. */
    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            startupBooking.join()  // see updateTask
            repository.delete(task.id)
            reminders.cancel(task.id)
        }
    }

    /** One place for the course rule, shared by addTask and updateTask. */
    private fun cleanCourse(course: String): String {
        val trimmed = course.trim()
        return if (trimmed.isEmpty()) "No course" else trimmed
    }

    /** Flip one task between done and not done. */
    fun toggle(task: TaskEntity) {
        viewModelScope.launch {
            startupBooking.join()  // see updateTask
            repository.setCompleted(task.id, !task.completed)
            // Ticked: the reminder is cancelled. Unticked: it is booked again
            // if the deadline is today or later.
            reminders.update(task.copy(completed = !task.completed))
        }
    }

    companion object {
        /**
         * A ViewModel cannot be created with `TasksViewModel(repository)` by the
         * UI, because Android decides when to create and destroy it. A factory
         * tells Android how to build this one. The course decks say to pass
         * constructor parameters directly instead of using a dependency
         * injection library, and this is the plain way to do that.
         */
        fun provideFactory(
            repository: TaskRepository,
            reminders: ReminderScheduler
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { TasksViewModel(repository, reminders) }
            }
    }
}
