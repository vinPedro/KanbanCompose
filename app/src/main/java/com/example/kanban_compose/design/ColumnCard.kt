package com.example.kanban_compose.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.example.kanban_compose.data.KanbanViewModel
import com.example.kanban_compose.model.Column
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.luminance

@Composable
fun ColumnCard(
    column: Column,
    viewModel: KanbanViewModel,
    onOpenTask: (String) -> Unit,
    onOpenColumn: (String) -> Unit,
    onRegisterBounds: (String, IntRect) -> Unit,
    columnBounds: Map<String, IntRect>
) {
    // 🎨 Corrige cor do fundo (mantém alpha original)
    val backgroundColor = Color(column.color).copy(alpha = 1f)

    // 📝 Ajusta cor do texto automaticamente
    val textColor =
        if (backgroundColor.luminance() < 0.5f) Color.White
        else Color.Black

    Card(
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight()
            .onGloballyPositioned { coords ->
                val left = coords.positionInWindow().x.roundToInt()
                val top = coords.positionInWindow().y.roundToInt()
                val right = left + coords.size.width
                val bottom = top + coords.size.height

                onRegisterBounds(column.id, IntRect(left, top, right, bottom))
            },
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // 🟦 Cabeçalho da coluna
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onOpenColumn(column.id) }
            ) {
                Text(
                    column.name,
                    color = textColor,
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }

            // 📌 Lista de tarefas
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                column.tasks.forEach { task ->

                    var dragX by remember { mutableStateOf(0f) }
                    var dragY by remember { mutableStateOf(0f) }

                    TaskCard(
                        task = task,
                        onClick = { onOpenTask(task.id) },
                        onDragUpdate = { x, y ->
                            dragX = x
                            dragY = y
                        },
                        onDragEnd = {
                            val offset = IntOffset(
                                dragX.roundToInt(),
                                dragY.roundToInt()
                            )

                            val targetColumnId = columnBounds.entries
                                .firstOrNull { it.value.contains(offset) }
                                ?.key

                            if (targetColumnId != null && targetColumnId != column.id) {
                                viewModel.moveTask(task.id, targetColumnId)
                            }
                        }
                    )
                }
            }

        }
    }
}
