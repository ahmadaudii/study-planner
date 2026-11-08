package com.example.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyplanner.data.AppDatabase
import com.example.studyplanner.data.TaskRepository
import com.example.studyplanner.ui.TasksScreen
import com.example.studyplanner.ui.TasksViewModel
import com.example.studyplanner.ui.theme.StudyPlannerTheme

/**
 * The one Activity of the app.
 *
 * Intro to Android deck: Android calls onCreate when it creates the screen.
 * Compose fundamentals deck: setContent starts the Compose UI tree.
 *
 * This file also builds the database and the repository once and hands the
 * repository down, which is what the decks mean by "use constructor parameters
 * directly" instead of a dependency injection library.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getInstance(applicationContext)
        val repository = TaskRepository(database.taskDao())

        setContent {
            StudyPlannerTheme {
                val viewModel: TasksViewModel = viewModel(
                    factory = TasksViewModel.provideFactory(repository)
                )
                TasksScreen(viewModel = viewModel)
            }
        }
    }
}
