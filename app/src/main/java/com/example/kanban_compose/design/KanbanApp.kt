package com.example.kanban_compose.design

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.kanban_compose.data.KanbanViewModel

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanbanApp(viewModel: KanbanViewModel) {
    val navController = rememberNavController()
    var showAddTask by remember { mutableStateOf(false) }
    var showAddColumn by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kanban") },
                actions = {
                    TextButton(onClick = { showAddTask = true }) { Text("Adicionar Tarefa") }
                    TextButton(onClick = { showAddColumn = true }) { Text("Adicionar Coluna") }
                }
            )
        }
    ) { innerPadding ->

        Box(modifier = Modifier.padding(innerPadding)) {
            NavGraph(
                navController = navController,
                viewModel = viewModel
            )
        }
    }


    // --- DIALOGS ---
    if (showAddTask) {
        AddTaskDialog(
            columns = viewModel.columns.value,
            onSave = { colId, task ->
                viewModel.addTask(colId, task)
                showAddTask = false
            },
            onCancel = { showAddTask = false }
        )
    }

    if (showAddColumn) {
        AddColumnDialog(
            onSave = { name, color ->
                viewModel.addColumn(name, color)
                showAddColumn = false
            },
            onCancel = { showAddColumn = false }
        )
    }
}
