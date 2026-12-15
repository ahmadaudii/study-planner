package com.example.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.studyplanner.data.AppDatabase
import com.example.studyplanner.data.TaskRepository
import com.example.studyplanner.data.holidays.HolidaysApi
import com.example.studyplanner.data.holidays.HolidaysRemoteDataSource
import com.example.studyplanner.data.holidays.HolidaysRepository
import com.example.studyplanner.ui.StudyPlannerApp
import com.example.studyplanner.ui.theme.StudyPlannerTheme

/**
 * The one Activity of the app.
 *
 * Intro to Android deck: Android calls onCreate when it creates the screen.
 * Compose fundamentals deck: setContent starts the Compose UI tree.
 *
 * This file also builds the database, the repositories and the web service
 * once and hands the repositories down, which is what the decks mean by "use constructor parameters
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

        // The holidays chain, built once, layer by layer (Network data with
        // Retrofit deck): the Retrofit service, the data source that calls
        // it, the repository that maps its replies.
        val holidaysRepository = HolidaysRepository(
            HolidaysRemoteDataSource(HolidaysApi.create())
        )

        setContent {
            StudyPlannerTheme {
                StudyPlannerApp(
                    repository = repository,
                    holidaysRepository = holidaysRepository
                )
            }
        }
    }
}
