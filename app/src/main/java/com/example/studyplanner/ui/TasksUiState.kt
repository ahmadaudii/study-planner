package com.example.studyplanner.ui

import com.example.studyplanner.data.TaskEntity

/**
 * The possible conditions of the Tasks screen
 * (ViewModel/MVVM deck, slide "A screen has more than one condition").
 *
 * A sealed interface means the compiler knows the complete list of cases,
 * so a `when` over it is exhaustive: if a state is added later, the UI
 * stops compiling until it is handled.
 */
sealed interface TasksUiState {

    /** Before the first list arrives from the database. */
    data object Loading : TasksUiState

    /** The database answered. The list may still be empty. */
    data class Content(val tasks: List<TaskEntity>) : TasksUiState

    /** Something went wrong and the user should be told. */
    data class Error(val message: String) : TasksUiState
}
