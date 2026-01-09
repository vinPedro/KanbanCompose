package com.example.kanban_compose.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kanban_compose.model.Column
import com.example.kanban_compose.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import com.example.kanban_compose.model.*

@HiltViewModel
class KanbanViewModel @Inject constructor(
    private val repository: KanbanRepository
) : ViewModel() {

    val columns: StateFlow<List<Column>> =
        repository.observeColumns()

    init {
        viewModelScope.launch {
            repository.refresh()
        }
    }

    // ---------- Queries ----------

    fun getColumnByIdState(id: String): StateFlow<Column?> =
        columns
            .map { it.firstOrNull { col -> col.id == id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun getTaskByIdState(id: String): StateFlow<Task?> =
        columns
            .map { cols -> cols.flatMap { it.tasks }.firstOrNull { it.id == id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ---------- Columns ----------

    fun addColumn(name: String, color: Int) {
        viewModelScope.launch {
            repository.addColumn(name, color)
        }
    }

    fun updateColumn(column: Column) {
        viewModelScope.launch {
            repository.updateColumn(column)
        }
    }

    fun removeColumn(id: String) {
        viewModelScope.launch {
            repository.deleteColumn(id)
        }
    }

    // ---------- Tasks ----------

    fun addTask(columnId: String, task: Task) {
        viewModelScope.launch {
            repository.addTask(
                columnId = columnId,
                task = task.copy(id = UUID.randomUUID().toString())
            )
        }
    }

    fun updateTask(task: Task) {
        val column = columns.value.firstOrNull { it.tasks.any { t -> t.id == task.id } }
            ?: return

        viewModelScope.launch {
            repository.updateTask(column.id, task)
        }
    }

    fun moveTask(taskId: String, toColumnId: String) {
        val column = columns.value.firstOrNull { it.tasks.any { t -> t.id == taskId } }
            ?: return

        val task = column.tasks.first { it.id == taskId }

        viewModelScope.launch {
            repository.updateTask(toColumnId, task)
        }
    }

    fun removeTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }
}
