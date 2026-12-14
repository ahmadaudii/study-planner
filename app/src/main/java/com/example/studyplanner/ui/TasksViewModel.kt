package com.example.studyplanner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studyplanner.data.TaskEntity
import com.example.studyplanner.data.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Owns the screen state and coordinates the work
 * (ViewModel/MVVM deck, slides "The ViewModel exposes state" and
 * "Events travel upward").
 *
 * The UI reads uiState and calls addTask / toggle. It never writes state
 * directly and never touches the repository.
 */
class TasksViewModel(private val repository: TaskRepository) : ViewModel() {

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

    /** Create a task. Called when the user presses Add. */
    fun addTask(title: String, course: String, dueDate: Long?) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val cleanCourse = course.trim()

        viewModelScope.launch {
            repository.save(
                TaskEntity(
                    id = UUID.randomUUID().toString(),
                    title = cleanTitle,
                    course = if (cleanCourse.isEmpty()) "No course" else cleanCourse,
                    dueDate = dueDate
                )
            )
        }
    }

    /** Flip one task between done and not done. */
    fun toggle(task: TaskEntity) {
        viewModelScope.launch {
            repository.setCompleted(task.id, !task.completed)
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
        fun provideFactory(repository: TaskRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { TasksViewModel(repository) }
            }
    }
}
