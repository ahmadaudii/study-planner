package com.example.studyplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyplanner.data.TaskEntity

/**
 * The whole Tasks screen.
 *
 * It does two things only: it renders the state it is given, and it reports
 * events (Compose fundamentals deck: "composables should describe UI from
 * inputs"). Every decision happens in the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: TasksViewModel) {

    // Subscribe to the ViewModel's state. The screen redraws on each emission.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Study & Deadline Planner") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            AddTaskForm(
                onAdd = { title, course -> viewModel.addTask(title, course) }
            )

            HorizontalDivider()

            // Exactly one state is rendered at a time. Because TasksUiState is a
            // sealed interface, the compiler checks that every case is handled.
            when (val state = uiState) {

                TasksUiState.Loading -> Text(
                    text = "Loading your tasks...",
                    style = MaterialTheme.typography.bodyMedium
                )

                is TasksUiState.Error -> Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )

                is TasksUiState.Content -> {

                    val doneCount = state.tasks.count { task -> task.completed }

                    Text(
                        text = "$doneCount of ${state.tasks.size} done",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (state.tasks.isEmpty()) {
                        Text(
                            text = "No tasks yet. Add your first one above.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = state.tasks,
                                key = { task -> task.id }
                            ) { task ->
                                TaskRow(
                                    task = task,
                                    onToggle = { selected -> viewModel.toggle(selected) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * The "create a task" form.
 *
 * The two text fields are temporary UI values, so they live here and not in the
 * ViewModel (Storage and persistence deck, slide "Campus Companion: one screen,
 * several kinds of state"). rememberSaveable keeps what the user has typed if
 * the screen is recreated, for example on rotation.
 */
@Composable
private fun AddTaskForm(onAdd: (String, String) -> Unit) {

    var title by rememberSaveable { mutableStateOf("") }
    var course by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        Text(
            text = "New task",
            style = MaterialTheme.typography.titleMedium
        )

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

        Button(
            onClick = {
                onAdd(title, course)   // report the event upward
                title = ""             // then clear the form
                course = ""
            },
            enabled = title.isNotBlank()
        ) {
            Text("Add task")
        }
    }
}

/**
 * One row.
 *
 * It receives one task and one callback. It owns neither the list nor the state
 * (Compose lists deck, slide "Workshop step 2: build TaskRow").
 */
@Composable
fun TaskRow(
    task: TaskEntity,
    onToggle: (TaskEntity) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.completed,
            onCheckedChange = { onToggle(task) }
        )

        Column {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (task.completed) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )
            Text(
                text = task.course,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/**
 * Preview, so a row can be checked without starting the emulator
 * (Compose fundamentals deck, slide "Preview before running the app").
 */
@Preview(showBackground = true)
@Composable
private fun TaskRowPreview() {
    Column {
        TaskRow(
            task = TaskEntity(id = "1", title = "Review Kotlin", course = "Mobile Dev"),
            onToggle = { }
        )
        TaskRow(
            task = TaskEntity(
                id = "2",
                title = "Submit proposal",
                course = "Project",
                completed = true
            ),
            onToggle = { }
        )
    }
}
