package com.example.studyplanner.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * The operations the rest of the app needs from the tasks table.
 *
 * Storage and persistence deck, slide "Room model: DAO":
 *   - queries return Flow so the UI can observe changes
 *   - writes are suspend functions
 *   - the DAO is an interface, not a composable
 */
@Dao
interface TaskDao {

    /** Unfinished tasks first, then by deadline. Re-emits after every change. */
    @Query("SELECT * FROM tasks ORDER BY completed, dueDate")
    fun observeAll(): Flow<List<TaskEntity>>

    /** Insert a new task, or replace it if the id already exists. */
    @Upsert
    suspend fun upsert(task: TaskEntity)

    /** Change only the completed column of one row. */
    @Query("UPDATE tasks SET completed = :completed WHERE id = :id")
    suspend fun updateCompleted(id: String, completed: Boolean)

    /**
     * Remove one task for good. Written as a @Query in the same style as
     * updateCompleted: plain SQL, one row picked by its id.
     */
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
}
