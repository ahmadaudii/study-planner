package com.example.studyplanner.ui

import com.example.studyplanner.data.TaskEntity

/**
 * The four ways the student can look at the list.
 *
 * It is an enum for the same reason as DueStatus: a small, fixed set of cases
 * known in advance (Kotlin classes deck). Each case carries the text of its
 * chip and the message shown when nothing matches, so the screen never needs
 * a `when` to find them.
 *
 * Enum values can be saved by rememberSaveable, which is how the selected
 * filter survives rotation (Storage and persistence deck, slide "Campus
 * Companion: one screen, several kinds of state": "Selected filter after
 * rotation -> rememberSaveable").
 */
enum class TaskFilter(val label: String, val emptyMessage: String) {
    ALL("All", "No tasks yet. Add your first one above."),
    TODAY("Today", "Nothing due today."),
    OVERDUE("Overdue", "Nothing overdue. Well done."),
    DONE("Done", "No finished tasks yet.")
}

/**
 * The tasks that match one filter.
 *
 * Today and Overdue only show unfinished tasks: a finished task is not
 * "overdue" any more. They use dueStatusOf, the same rule that colours the
 * rows, so a row labelled "Due today" can never appear under Overdue.
 *
 * Kotlin's filter keeps the order of the list it is given. The list arrives
 * already sorted by the database (unfinished first, then by deadline), so the
 * filtered list keeps that order. Nothing is sorted here.
 */
fun filterTasks(tasks: List<TaskEntity>, filter: TaskFilter): List<TaskEntity> =
    when (filter) {
        TaskFilter.ALL -> tasks
        TaskFilter.TODAY -> tasks.filter { task ->
            !task.completed && dueStatusOf(task.dueDate) == DueStatus.TODAY
        }
        TaskFilter.OVERDUE -> tasks.filter { task ->
            !task.completed && dueStatusOf(task.dueDate) == DueStatus.OVERDUE
        }
        TaskFilter.DONE -> tasks.filter { task -> task.completed }
    }
