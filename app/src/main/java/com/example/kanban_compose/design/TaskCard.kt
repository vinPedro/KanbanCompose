package com.example.kanban_compose.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kanban_compose.model.Task

@Composable
fun TaskCard(
    task: Task,
    onClick: () -> Unit,
    onDragUpdate: (Float, Float) -> Unit,
    onDragEnd: () -> Unit
) {
    var cardOffsetX by remember { mutableStateOf(0f) }
    var cardOffsetY by remember { mutableStateOf(0f) }

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick() }  // <<< AGORA FUNCIONA
            .onGloballyPositioned { coords ->
                cardOffsetX = coords.positionInWindow().x
                cardOffsetY = coords.positionInWindow().y
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, _ ->

                        val globalX = cardOffsetX + change.position.x
                        val globalY = cardOffsetY + change.position.y

                        onDragUpdate(globalX, globalY)
                    },
                    onDragEnd = {
                        onDragEnd()
                    }
                )
            }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(task.color))
        ) {
            Text(
                task.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
