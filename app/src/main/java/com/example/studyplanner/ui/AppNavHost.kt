package com.example.studyplanner.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studyplanner.data.TaskRepository
import com.example.studyplanner.data.holidays.HolidaysRepository
import com.example.studyplanner.reminders.ReminderScheduler

/**
 * The whole app: three screens and the way between them.
 *
 * Navigation Compose deck, slides "One Activity hosts the navigation graph"
 * and "A minimal NavHost maps routes to screens":
 *   - route        a plain string naming a place: "tasks", "edit" or
 *                  "holidays"
 *   - destination  the screen drawn for a route
 *   - NavHost      the container that shows the current destination
 *   - NavController the object that moves between routes and keeps the
 *                  Back stack, e.g. [ tasks, edit ] while editing
 *
 * MainActivity only calls StudyPlannerApp. This function is the navigation
 * boundary: the screens below never receive the NavController, only
 * callbacks that say what the user wants.
 */
@Composable
fun StudyPlannerApp(
    repository: TaskRepository,
    holidaysRepository: HolidaysRepository,
    reminders: ReminderScheduler
) {

    // One ViewModel for both screens, because both show the same tasks.
    // It is created here, above the NavHost, so the list and the Edit screen
    // get the very same object (ViewModel/MVVM deck: pass the repository in
    // through the factory, no dependency injection library).
    val viewModel: TasksViewModel = viewModel(
        factory = TasksViewModel.provideFactory(repository, reminders)
    )

    val navController = rememberNavController()

    // Which task the Edit screen should show.
    //
    // The deck puts route arguments (like "edit/42") under "Later in
    // navigation", so the id is not passed inside the route. Instead it is
    // remembered here, one level above both screens. It is a UI value, like
    // the text typed in a form, so rememberSaveable keeps it through rotation.
    var selectedTaskId by rememberSaveable { mutableStateOf<String?>(null) }

    // Is this route the screen currently on top of the Back stack?
    //
    // Why this check exists: when you leave a screen, it stays visible and
    // tappable for a moment while it fades out. A fast double tap on Back or
    // Save would otherwise call popBackStack() twice. The first call removes
    // "edit"; the second would remove "tasks" too, leaving an empty, white
    // screen. Checking the current route first makes every tap after the
    // first one do nothing. The same check stops a double tap on Edit from
    // opening two Edit screens on top of each other.
    fun isOnTop(route: String): Boolean =
        navController.currentDestination?.route == route

    NavHost(
        navController = navController,
        startDestination = "tasks"
    ) {

        composable("tasks") {
            TasksScreen(
                viewModel = viewModel,
                onOpenTask = { task ->
                    if (isOnTop("tasks")) {
                        selectedTaskId = task.id
                        navController.navigate("edit")
                    }
                },
                onOpenHolidays = {
                    if (isOnTop("tasks")) {
                        navController.navigate("holidays")
                    }
                }
            )
        }

        composable("holidays") {
            // This ViewModel is created here, inside the route, and not above
            // the NavHost like TasksViewModel: only this screen uses it. It
            // then lives as long as this screen is on the Back stack (it
            // survives rotation) and is cleared when the user goes back,
            // which also cancels a download still in progress.
            val holidaysViewModel: HolidaysViewModel = viewModel(
                factory = HolidaysViewModel.provideFactory(holidaysRepository)
            )
            val holidaysState by holidaysViewModel.uiState.collectAsStateWithLifecycle()

            HolidaysScreen(
                uiState = holidaysState,
                year = holidaysViewModel.year,
                onRetry = { holidaysViewModel.retry() },
                onBack = {
                    if (isOnTop("holidays")) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable("edit") {
            // The Edit screen gets the same screen state as the list, plus the
            // id of the task to show, and finds the task itself. That way it
            // can tell "still loading" apart from "this task is gone".
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            EditTaskScreen(
                uiState = uiState,
                taskId = selectedTaskId,
                onSave = { task, title, course, dueDate ->
                    if (isOnTop("edit")) {
                        viewModel.updateTask(task, title, course, dueDate)
                        navController.popBackStack()
                    }
                },
                onDelete = { task ->
                    if (isOnTop("edit")) {
                        viewModel.deleteTask(task)
                        navController.popBackStack()
                    }
                },
                // Back always uses popBackStack(), never navigate("tasks"):
                // navigating would put a second Tasks screen on the stack
                // (deck, slide "Navigation checklist", common bug).
                onBack = {
                    if (isOnTop("edit")) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}
