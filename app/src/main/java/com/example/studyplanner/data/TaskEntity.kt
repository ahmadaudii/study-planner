package com.example.studyplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row of the "tasks" table.
 *
 * This is a data class (Kotlin classes deck) and a Room entity
 * (Storage and persistence deck, slide "Room model: Entity").
 *
 * dueDate stays nullable because a task does not have to have a deadline.
 * The DAO query orders by it, so tasks with a deadline sort by date and the
 * ones without fall into place around them.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val course: String,
    val dueDate: Long? = null,
    val completed: Boolean = false
)
