package com.example.kanban_compose.design

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.kanban_compose.data.KanbanViewModel

@Composable
fun KanbanBoard(
    viewModel: KanbanViewModel,
    navController: NavHostController,
    onOpenTask: (String) -> Unit
) {
    val columns = viewModel.columns.collectAsState().value
    val columnBounds = remember { mutableStateMapOf<String, IntRect>() }

    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        columns.forEach { column ->
            ColumnCard(
                column = column,
                viewModel = viewModel,
                onOpenTask = onOpenTask,

                // 👉 ADICIONAR ESSA LINHA!
                onOpenColumn = { columnId ->
                    navController.navigate(
                        Screen.ColumnDetailScreen.createRoute(columnId)
                    )
                },

                onRegisterBounds = { id, rect -> columnBounds[id] = rect },
                columnBounds = columnBounds
            )
        }
    }
}

