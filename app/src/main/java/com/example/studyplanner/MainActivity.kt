package com.example.studyplanner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.studyplanner.data.AppDatabase
import com.example.studyplanner.data.TaskRepository
import com.example.studyplanner.data.holidays.HolidaysApi
import com.example.studyplanner.data.holidays.HolidaysRemoteDataSource
import com.example.studyplanner.data.holidays.HolidaysRepository
import com.example.studyplanner.reminders.ReminderScheduler
import com.example.studyplanner.reminders.createReminderChannel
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

    /**
     * Asks the user "Allow Study Planner to send you notifications?".
     *
     * From Android 13 (API 33), showing notifications is a runtime
     * permission: the app must ask, and the user may refuse. This launcher
     * shows Android's own permission dialog. The answer needs no handling
     * here: if the user refuses, the app works exactly the same, and the
     * reminder job checks the permission itself before showing anything.
     * It must be created as a property, before the Activity starts.
     */
    private val askNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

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

        // Deadline reminders (feature 5): the notification channel, and the
        // scheduler the ViewModel uses to book and cancel reminders.
        createReminderChannel(this)
        val reminders = ReminderScheduler(applicationContext)

        // Ask for notification permission when the app is opened, only on
        // Android 13+ and only while it is not granted. Not again after a
        // rotation (then savedInstanceState is not null). If the user refuses,
        // the next launch asks again; after two refusals Android itself stops
        // showing the question, and the user can still allow it in Settings.
        if (savedInstanceState == null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            askNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            StudyPlannerTheme {
                StudyPlannerApp(
                    repository = repository,
                    holidaysRepository = holidaysRepository,
                    reminders = reminders
                )
            }
        }
    }
}
