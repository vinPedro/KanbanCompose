package com.example.kanban_compose.data

import com.example.kanban_compose.model.*
import kotlinx.coroutines.flow.*
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KanbanRepository @Inject constructor(
    private val remote: KanbanRemoteDataSource
) {

    private val columnsFlow = MutableStateFlow<List<Column>>(emptyList())
    fun observeColumns(): StateFlow<List<Column>> = columnsFlow

    suspend fun refresh() {
        val columnsDto = remote.fetchColumns()
        val tasksDto = remote.fetchTasks()

        val columns = columnsDto.map { col ->
            Column(
                id = col.id,
                name = col.name,
                color = col.color,
                tasks = tasksDto
                    .filter { it.columnId == col.id }
                    .map {
                        Task(
                            id = it.id,
                            title = it.title,
                            description = it.description,
                            color = it.color
                        )
                    }.toMutableList()
            )
        }

        columnsFlow.value = columns
    }

    // ---------- Columns ----------

    suspend fun addColumn(name: String, color: Int) {
        remote.createColumn(
            ColumnDto(
                id = UUID.randomUUID().toString(),
                name = name,
                color = color
            )
        )
        refresh()
    }

    suspend fun updateColumn(column: Column) {
        remote.updateColumn(
            ColumnDto(id = column.id, name = column.name, color = column.color)
        )
        refresh()
    }

    suspend fun deleteColumn(id: String) {
        remote.deleteColumn(id)
        refresh()
    }

    // ---------- Tasks ----------

    suspend fun addTask(columnId: String, task: Task) {
        remote.createTask(
            TaskDto(
                id = task.id,
                title = task.title,
                description = task.description,
                color = task.color,
                columnId = columnId
            )
        )
        refresh()
    }

    suspend fun updateTask(columnId: String, task: Task) {
        remote.updateTask(
            TaskDto(
                id = task.id,
                title = task.title,
                description = task.description,
                color = task.color,
                columnId = columnId
            )
        )
        refresh()
    }

    suspend fun deleteTask(id: String) {
        remote.deleteTask(id)
        refresh()
    }
}
