package com.example.studyplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studyplanner.data.TaskEntity

/**
 * The second screen: change one task, or delete it.
 *
 * Like TasksScreen it only renders and reports (Compose fundamentals deck,
 * "composables should describe UI from inputs"). It receives the screen state,
 * the id of the task to show, and three callbacks. It never sees the database
 * or the NavController: the NavHost in AppNavHost.kt decides what Save,
 * Delete and Back mean (Navigation Compose deck, slide "Screens receive intent
 * through callbacks").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    uiState: TasksUiState,
    taskId: String?,
    onSave: (task: TaskEntity, title: String, course: String, dueDate: Long?) -> Unit,
    onDelete: (task: TaskEntity) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            // A visible Back arrow as well as the phone's own Back gesture
            // (Navigation Compose deck, slide "Events can provide an explicit
            // Back action"). Both end up in the same onBack.
            TopAppBar(
                title = { Text("Edit task") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Exactly one state is drawn at a time, the same pattern as
            // TasksScreen. The sealed interface makes the compiler check that
            // Loading, Error and Content are all handled.
            when (val state = uiState) {

                // For example just after Android restarts the app on this
                // screen: the list has not arrived from the database yet.
                TasksUiState.Loading -> Text(
                    text = "Loading your task...",
                    style = MaterialTheme.typography.bodyMedium
                )

                is TasksUiState.Error -> Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )

                is TasksUiState.Content -> {
                    val task = state.tasks.find { candidate -> candidate.id == taskId }

                    if (task == null) {
                        // The list has arrived but the task is not in it,
                        // for example because it was just deleted.
                        Text(
                            text = "This task is no longer available.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = onBack) {
                            Text("Back to the list")
                        }
                    } else {
                        EditTaskForm(
                            task = task,
                            onSave = { title, course, dueDate ->
                                onSave(task, title, course, dueDate)
                            },
                            onDelete = { onDelete(task) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * The fields and buttons of the Edit screen.
 *
 * The typed values are temporary UI values, exactly like the Add form's, so
 * they live here with rememberSaveable (Storage and persistence deck, slide
 * "Campus Companion: one screen, several kinds of state"). They start from the
 * task's saved values, and survive rotation. Nothing reaches the database
 * until Save is pressed, which is why Back throws the changes away.
 *
 * rememberSaveable(task.id) means "start again from the saved values if a
 * different task is shown", so one task's text never leaks into another's.
 */
@Composable
private fun EditTaskForm(
    task: TaskEntity,
    onSave: (String, String, Long?) -> Unit,
    onDelete: () -> Unit
) {
    var title by rememberSaveable(task.id) { mutableStateOf(task.title) }
    var course by rememberSaveable(task.id) { mutableStateOf(task.course) }
    var dueDate by rememberSaveable(task.id) { mutableStateOf(task.dueDate) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = title,
        onValueChange = { newValue -> title = newValue },
        label = { Text("Task title") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = course,
        onValueChange = { newValue -> course = newValue },
        label = { Text("Course") },
        modifier = Modifier.fillMaxWidth()
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = { showDatePicker = true }) {
            Text(if (dueDate == null) "Pick a deadline" else formatDueDate(dueDate))
        }
        if (dueDate != null) {
            TextButton(onClick = { dueDate = null }) {
                Text("Clear")
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Same rule as the Add button: no saving with an empty title.
        Button(
            onClick = { onSave(title, course, dueDate) },
            enabled = title.isNotBlank()
        ) {
            Text("Save")
        }

        // Deleting cannot be undone, so this button only opens a question.
        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Delete")
        }
    }

    if (showDatePicker) {
        DeadlinePickerDialog(
            initialDate = dueDate,
            onPicked = { picked ->
                dueDate = picked
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    // "Are you sure?" pop-up. AlertDialog is not in the slides, but it works
    // the same way as the DatePickerDialog above: it is shown only while a
    // Boolean is true, and its buttons report what the user chose.
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this task?") },
            text = { Text("\"${task.title}\" will be removed. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/** Preview of the Edit screen with a sample task (Compose fundamentals deck). */
@Preview(showBackground = true)
@Composable
private fun EditTaskScreenPreview() {
    EditTaskScreen(
        uiState = TasksUiState.Content(
            listOf(TaskEntity(id = "1", title = "Review Kotlin", course = "Mobile Dev"))
        ),
        taskId = "1",
        onSave = { _, _, _, _ -> },
        onDelete = { },
        onBack = { }
    )
}
