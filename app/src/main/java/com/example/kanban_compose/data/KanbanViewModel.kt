package com.example.kanban_compose.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kanban_compose.model.Column
import com.example.kanban_compose.model.Task
import com.example.kanban_compose.model.ColumnEntity
import com.example.kanban_compose.model.TaskEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class KanbanViewModel @Inject constructor(
    private val repository: KanbanRepository,      // repository trabalha com Entities
    private val prefs: UserPrefsDataStore
) : ViewModel() {

    // UI consome Column (modelo), não ColumnEntity
    private val _columns = MutableStateFlow<List<Column>>(emptyList())
    val columns: StateFlow<List<Column>> = _columns.asStateFlow()

    init {
        // Combina os flows do repository (entities) e converte para models usados pela UI
        viewModelScope.launch {
            combine(
                repository.columnsFlow, // Flow<List<ColumnEntity>>
                repository.tasksFlow    // Flow<List<TaskEntity>>
            ) { colEntities, taskEntities ->

                // Convert ColumnEntity + TaskEntity -> Column (com lista de Task)
                colEntities.map { colEntity ->
                    val tasksForColumn = taskEntities
                        .filter { it.columnId == colEntity.id }
                        .map { taskEntity ->
                            Task(
                                id = taskEntity.id,
                                title = taskEntity.title,
                                description = taskEntity.description,
                                color = taskEntity.color
                            )
                        }.toMutableList()

                    Column(
                        id = colEntity.id,
                        name = colEntity.name,
                        color = colEntity.color,
                        tasks = tasksForColumn
                    )
                }
            }.collect { modelColumns ->
                _columns.value = modelColumns
            }
        }
    }

    // -----------------------
    // COLUMN OPERATIONS (persist via Entities)
    // -----------------------

    fun getTaskByIdState(taskId: String): Flow<Task?> =
        columns.map { cols ->
            cols.flatMap { it.tasks }.find { it.id == taskId }
        }

    fun getColumnByIdState(columnId: String): Flow<Column?> =
        columns.map { cols ->
            cols.find { it.id == columnId }
        }

    fun addColumn(name: String, color: Int) {
        val entity = ColumnEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            color = color
        )
        viewModelScope.launch { repository.insertColumn(entity) }
    }

    fun updateColumn(id: String, name: String, color: Int) {
        // busca no state (modelo Column) apenas para validar/pegar id — não converter entity -> model
        val currentModel = _columns.value.find { it.id == id } ?: return

        val updatedEntity = ColumnEntity(
            id = currentModel.id,
            name = name,
            color = color
        )
        viewModelScope.launch { repository.insertColumn(updatedEntity) }
    }

    fun removeColumn(id: String) {
        viewModelScope.launch { repository.deleteColumn(id) }
    }

    // -----------------------
    // TASK OPERATIONS (persist via Entities)
    // -----------------------

    fun addTask(columnId: String, task: Task) {
        val entity = TaskEntity(
            id = task.id,
            title = task.title,
            description = task.description,
            color = task.color,
            columnId = columnId
        )
        viewModelScope.launch { repository.insertTask(entity) }
    }

    fun updateTask(task: Task) {
        // encontra a coluna modelo que contém a task para recuperar o columnId
        val containingColumn = _columns.value.firstOrNull { col -> col.tasks.any { t -> t.id == task.id } }
            ?: return

        val entity = TaskEntity(
            id = task.id,
            title = task.title,
            description = task.description,
            color = task.color,
            columnId = containingColumn.id
        )
        viewModelScope.launch { repository.insertTask(entity) }
    }

    fun removeTask(taskId: String) {
        viewModelScope.launch { repository.deleteTaskById(taskId) }
    }

    // -----------------------
    // MOVE TASK (atualiza columnId da TaskEntity)
    // -----------------------

    fun moveTask(taskId: String, toColumnId: String, toPosition: Int = -1) {
        val sourceColumn = _columns.value.firstOrNull { col -> col.tasks.any { it.id == taskId } } ?: return
        val taskModel = sourceColumn.tasks.first { it.id == taskId }

        val updatedEntity = TaskEntity(
            id = taskModel.id,
            title = taskModel.title,
            description = taskModel.description,
            color = taskModel.color,
            columnId = toColumnId
        )

        viewModelScope.launch { repository.insertTask(updatedEntity) }
        // Observação: a ordem (position) precisa ser tratada em memória na UI se você quiser controlar índices.
    }

    // -----------------------
    // DATASTORE
    // -----------------------

    fun saveLastSelectedColumn(columnId: String) {
        viewModelScope.launch { prefs.setLastColumn(columnId) }
    }

    suspend fun loadLastSelectedColumn(): String = prefs.getLastColumn()
}
