package com.example.studyplanner.data

import kotlinx.coroutines.flow.Flow

/**
 * The boundary between the ViewModel and storage
 * (ViewModel/MVVM deck: "A repository is a boundary, not a ceremony").
 *
 * The ViewModel asks for app-level operations. It never sees Room, SQL,
 * or the DAO. If the tasks later came from a server instead, only this
 * file would change.
 */
class TaskRepository(private val dao: TaskDao) {

    val tasks: Flow<List<TaskEntity>> = dao.observeAll()

    suspend fun save(task: TaskEntity) = dao.upsert(task)

    suspend fun setCompleted(id: String, completed: Boolean) =
        dao.updateCompleted(id, completed)
}
