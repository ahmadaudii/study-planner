package com.example.studyplanner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The Room database itself (Storage and persistence deck, slide
 * "Room database and repository").
 *
 * getInstance uses a companion object as a singleton, which is the
 * "Singleton" use case from the Kotlin classes deck. Building the database
 * is expensive, so the app builds it once and reuses it.
 */
@Database(entities = [TaskEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {

        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            val existing = instance
            if (existing != null) return existing

            val created = Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "study_planner.db"
            ).build()

            instance = created
            return created
        }
    }
}
