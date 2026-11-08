package com.example.studyplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row of the "tasks" table.
 *
 * This is a data class (Kotlin classes deck) and a Room entity
 * (Storage and persistence deck, slide "Room model: Entity").
 *
 * dueDate is kept nullable because the deadline field belongs to a later
 * milestone. The DAO query already orders by it, so nothing has to change
 * when we start collecting a date.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val course: String,
    val dueDate: Long? = null,
    val completed: Boolean = false
)
