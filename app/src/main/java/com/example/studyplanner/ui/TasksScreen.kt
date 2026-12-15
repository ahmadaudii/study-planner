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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
 * inputs"). Every decision about the data happens in the ViewModel. The one
 * thing the screen decides is which rows to show for the selected filter,
 * because the filter is a UI choice (see TaskFilter.kt).
 *
 * onOpenTask is how this screen says "the user wants to edit this task", and
 * onOpenHolidays "the user wants to see the holidays". The
 * screen does not know how navigation works; the NavHost in AppNavHost.kt
 * decides what that means (Navigation Compose deck, slide "Screens receive
 * intent through callbacks").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    onOpenTask: (TaskEntity) -> Unit,
    onOpenHolidays: () -> Unit
) {

    // Subscribe to the ViewModel's state. The screen redraws on each emission.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Which filter chip is selected. It is a UI choice, not application data,
    // so it lives here and not in the ViewModel. rememberSaveable keeps it
    // through rotation (Storage and persistence deck: "Selected filter after
    // rotation -> rememberSaveable").
    var selectedFilter by rememberSaveable { mutableStateOf(TaskFilter.ALL) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study & Deadline Planner") },
                // actions = buttons on the right of the top bar. This one
                // only reports the wish to open Holidays, like onOpenTask.
                actions = {
                    TextButton(onClick = onOpenHolidays) {
                        Text("Holidays")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            AddTaskForm(
                onAdd = { title, course, dueDate ->
                    viewModel.addTask(title, course, dueDate)
                    // Show every task again, so the new one is always visible.
                    // Otherwise a task added while "Done" is selected would be
                    // saved but hidden, which looks like the Add button failed.
                    selectedFilter = TaskFilter.ALL
                }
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

                    // The counter always counts every task, whatever the filter.
                    val doneCount = state.tasks.count { task -> task.completed }

                    Text(
                        text = "$doneCount of ${state.tasks.size} done",
                        style = MaterialTheme.typography.titleMedium
                    )

                    FilterRow(
                        selected = selectedFilter,
                        onSelect = { filter -> selectedFilter = filter }
                    )

                    // The rows to draw: the database's list, minus the ones the
                    // selected filter hides. Worked out again on every new list,
                    // so a task ticked under "Today" leaves it straight away.
                    val shownTasks = filterTasks(state.tasks, selectedFilter)

                    if (shownTasks.isEmpty()) {
                        Text(
                            text = selectedFilter.emptyMessage,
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
                                items = shownTasks,
                                key = { task -> task.id }
                            ) { task ->
                                TaskRow(
                                    task = task,
                                    onToggle = { selected -> viewModel.toggle(selected) },
                                    onOpen = { selected -> onOpenTask(selected) }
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
 * The typed text and the chosen date are temporary UI values, so they live here
 * and not in the ViewModel (Storage and persistence deck, slide "Campus
 * Companion: one screen, several kinds of state"). rememberSaveable keeps them
 * if the screen is recreated, for example on rotation.
 */
@Composable
private fun AddTaskForm(onAdd: (String, String, Long?) -> Unit) {

    var title by rememberSaveable { mutableStateOf("") }
    var course by rememberSaveable { mutableStateOf("") }
    var dueDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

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

        Button(
            onClick = {
                onAdd(title, course, dueDate)   // report the event upward
                title = ""                      // then clear the form
                course = ""
                dueDate = null
            },
            enabled = title.isNotBlank()
        ) {
            Text("Add task")
        }
    }

    // The pop-up is part of the form's description, so it is written here and
    // appears only while showDatePicker is true. The pop-up itself lives in
    // DeadlinePickerDialog.kt because the Edit screen uses it too.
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
}

/**
 * The four filter chips: All, Today, Overdue, Done.
 *
 * FilterChip is the Material 3 component for "pick one of a few filters". It
 * comes with the material3 library the app already uses; the decks do not
 * show it by name. Like TaskRow, it owns no state: it is told which chip is
 * selected and reports a tap through onSelect.
 */
@Composable
private fun FilterRow(selected: TaskFilter, onSelect: (TaskFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // TaskFilter.entries is the list of every value of the enum, in order.
        for (filter in TaskFilter.entries) {
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(filter.label) }
            )
        }
    }
}

/**
 * One row.
 *
 * It receives one task and two callbacks. It owns neither the list nor the state
 * (Compose lists deck, slide "Workshop step 2: build TaskRow").
 *
 * The Edit button is a plain Button-style onClick, which is what the decks
 * teach; it reports "open this task" and nothing else.
 */
@Composable
fun TaskRow(
    task: TaskEntity,
    onToggle: (TaskEntity) -> Unit,
    onOpen: (TaskEntity) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.completed,
            onCheckedChange = { onToggle(task) }
        )

        // weight(1f) lets the text take the free width, which pushes the Edit
        // button to the right-hand edge of the row.
        Column(modifier = Modifier.weight(1f)) {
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
            Text(
                text = dueLabel(task.dueDate),
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    // A finished task is never urgent, whatever its date says.
                    task.completed -> MaterialTheme.colorScheme.onSurfaceVariant
                    dueStatusOf(task.dueDate) == DueStatus.OVERDUE ->
                        MaterialTheme.colorScheme.error
                    dueStatusOf(task.dueDate) == DueStatus.TODAY ->
                        MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        TextButton(onClick = { onOpen(task) }) {
            Text("Edit")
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
            onToggle = { },
            onOpen = { }
        )
        TaskRow(
            task = TaskEntity(
                id = "2",
                title = "Submit proposal",
                course = "Project",
                completed = true
            ),
            onToggle = { },
            onOpen = { }
        )
    }
}

/**
 * Preview of the filter chips, with Today selected, so their look can be
 * checked without the emulator (Compose fundamentals deck, slide "Preview
 * before running the app").
 */
@Preview(showBackground = true)
@Composable
private fun FilterRowPreview() {
    FilterRow(selected = TaskFilter.TODAY, onSelect = { })
}
