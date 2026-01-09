package com.example.kanban_compose.data

import com.example.kanban_compose.KanbanApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KanbanRemoteDataSource @Inject constructor(
    private val api: KanbanApi
) {

    // ---------- Fetch ----------

    suspend fun fetchColumns(): List<ColumnDto> =
        api.getColumns()

    suspend fun fetchTasks(): List<TaskDto> =
        api.getTasks()

    // ---------- Columns ----------

    suspend fun createColumn(column: ColumnDto) =
        api.createColumn(column)

    suspend fun updateColumn(column: ColumnDto) =
        api.updateColumn(column.id, column)

    suspend fun deleteColumn(id: String) =
        api.deleteColumn(id)

    // ---------- Tasks ----------

    suspend fun createTask(task: TaskDto) =
        api.createTask(task)

    suspend fun updateTask(task: TaskDto) =
        api.updateTask(task.id, task)

    suspend fun deleteTask(id: String) =
        api.deleteTask(id)
}
