package com.example.kanban_compose.data

import androidx.lifecycle.ViewModel
import com.example.kanban_compose.model.Column
import com.example.kanban_compose.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.forEach
import java.util.UUID

class KanbanViewModel : ViewModel() {

    private val _columns = MutableStateFlow<List<Column>>(emptyList())
    val columns: StateFlow<List<Column>> = _columns.asStateFlow()

    init {
        _columns.value = listOf(
            Column(name = "To Do", color = 0xFF89CFF0.toInt()),
            Column(name = "Doing", color = 0xFFFADCDC.toInt()),
            Column(name = "Done", color = 0xFF77DD77.toInt())
        )
    }

    // -----------------------
    // ACCESSORS (STATE-FLOW)
    // -----------------------
    fun getTaskByIdState(id: String) =
        columns.map { list -> list.flatMap { it.tasks }.find { it.id == id } }

    fun getColumnByIdState(id: String) =
        columns.map { list -> list.find { it.id == id } }

    // -----------------------
    // COLUMN OPS
    // -----------------------
    fun updateColumn(id: String, name: String, color: Int) {
        _columns.value = _columns.value.map { col ->
            if (col.id == id) col.copy(name = name, color = color)
            else col
        }
    }


    fun removeColumn(id: String) {
        _columns.value = _columns.value.filterNot { it.id == id }
    }

    // -----------------------
    // TASK OPS
    // -----------------------
    fun updateTask(updated: Task) {

        val newColumns = _columns.value.toMutableList()

        for (i in newColumns.indices) {
            val col = newColumns[i]
            val index = col.tasks.indexOfFirst { it.id == updated.id }

            if (index != -1) {
                val newTasks = col.tasks.toMutableList()
                newTasks[index] = updated

                newColumns[i] = col.copy(tasks = newTasks)
                break
            }
        }

        _columns.value = newColumns
    }


    fun moveTask(taskId: String, toColumnId: String, toPosition: Int = -1) {
        val newColumns = _columns.value.toMutableList()

        var movingTask: Task? = null
        var fromColIndex = -1
        var fromTasks: MutableList<Task>? = null

        // 1. Encontrar a coluna de origem
        for (i in newColumns.indices) {
            val tasks = newColumns[i].tasks
            val task = tasks.find { it.id == taskId }
            if (task != null) {
                movingTask = task
                fromColIndex = i
                fromTasks = tasks.toMutableList()
                fromTasks!!.remove(task)
                break
            }
        }

        if (movingTask == null) return

        // 2. Atualizar coluna de origem
        newColumns[fromColIndex] =
            newColumns[fromColIndex].copy(tasks = fromTasks!!)

        // 3. Encontrar coluna destino
        val toColIndex = newColumns.indexOfFirst { it.id == toColumnId }
        if (toColIndex == -1) return

        val toTasks = newColumns[toColIndex].tasks.toMutableList()

        // 4. Inserir
        if (toPosition in 0..toTasks.size) {
            toTasks.add(toPosition, movingTask)
        } else {
            toTasks.add(movingTask)
        }

        // 5. Atualizar coluna de destino
        newColumns[toColIndex] =
            newColumns[toColIndex].copy(tasks = toTasks)

        // 6. Atualiza o stateflow
        _columns.value = newColumns
    }




    fun addColumn(name: String, color: Int) {
        _columns.value = _columns.value + Column(
            id = UUID.randomUUID().toString(),
            name = name,
            color = color
        )
    }

    fun addTask(columnId: String, task: Task) {
        _columns.value = _columns.value.map { col ->
            if (col.id == columnId) {
                col.copy(tasks = (col.tasks + task).toMutableList())
            } else col
        }
    }

    fun removeTask(taskId: String) {
        _columns.value = _columns.value.map { col ->
            col.copy(tasks = col.tasks.filterNot { it.id == taskId }.toMutableList())
        }
    }



}
