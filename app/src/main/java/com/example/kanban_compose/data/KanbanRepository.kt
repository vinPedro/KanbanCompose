package com.example.kanban_compose.data

import com.example.kanban_compose.data.dao.ColumnDao
import com.example.kanban_compose.data.dao.TaskDao
import com.example.kanban_compose.model.ColumnEntity
import com.example.kanban_compose.model.TaskEntity
import kotlinx.coroutines.flow.Flow

class KanbanRepository(
    private val columnDao: ColumnDao,
    private val taskDao: TaskDao
) {

    // Flows expostos para o ViewModel
    val columnsFlow: Flow<List<ColumnEntity>> = columnDao.getAll()
    val tasksFlow: Flow<List<TaskEntity>> = taskDao.getAll()

    // -------------------------
    // Column operations
    // -------------------------
    suspend fun insertColumn(column: ColumnEntity) =
        columnDao.insert(column)

    suspend fun updateColumn(column: ColumnEntity) =
        columnDao.update(column)

    suspend fun deleteColumn(columnId: String) =
        columnDao.deleteById(columnId)

    // -------------------------
    // Task operations
    // -------------------------

    // Insere ou atualiza (onConflict REPLACE no DAO)
    suspend fun insertTask(task: TaskEntity) =
        taskDao.insert(task)

    // Atualiza explicitamente (se o DAO tiver @Update)
    suspend fun updateTask(task: TaskEntity) =
        taskDao.update(task)

    // Deleta passando a entidade
    suspend fun deleteTask(task: TaskEntity) =
        taskDao.delete(task)

    // Deleta por id (mais conveniente)
    suspend fun deleteTaskById(taskId: String) =
        taskDao.deleteById(taskId)

    // Retorna tasks de uma coluna (Flow)
    fun getTasksByColumn(columnId: String): Flow<List<TaskEntity>> =
        taskDao.getByColumn(columnId)
}
