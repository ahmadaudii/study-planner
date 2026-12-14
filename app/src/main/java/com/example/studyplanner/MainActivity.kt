package com.example.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.studyplanner.data.AppDatabase
import com.example.studyplanner.data.TaskRepository
import com.example.studyplanner.ui.StudyPlannerApp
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
 *
 * It does not decide which screen is visible. StudyPlannerApp (AppNavHost.kt)
 * owns navigation (Navigation Compose deck, slide "One Activity hosts the
 * navigation graph").
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getInstance(applicationContext)
        val repository = TaskRepository(database.taskDao())

        setContent {
            StudyPlannerTheme {
                StudyPlannerApp(repository = repository)
            }
        }
    }
}
