package com.example.kanban_compose.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.kanban_compose.data.KanbanViewModel

@Composable
fun TaskDetailScreen(
    taskId: String,
    viewModel: KanbanViewModel,
    onBack: () -> Unit
) {
    val task = viewModel.getTaskByIdState(taskId)
        .collectAsState(initial = null).value ?: return

    var title by remember(task) { mutableStateOf(task.title) }
    var desc by remember(task) { mutableStateOf(task.description) }

    val initialColor = Color(task.color)
    var hue by remember(task) { mutableStateOf(initialColor.hsvHue()) }
    var saturation by remember(task) { mutableStateOf(initialColor.hsvSaturation()) }
    var value by remember(task) { mutableStateOf(initialColor.hsvValue()) }

    val color = Color.hsv(hue, saturation, value)

    var hex by remember(task) {
        mutableStateOf("#" + color.toArgb().toUInt().toString(16).takeLast(6))
    }

    fun updateFromHex(hexValue: String) {
        runCatching {
            val parsed = Color(android.graphics.Color.parseColor(hexValue))
            hue = parsed.hsvHue()
            saturation = parsed.hsvSaturation()
            value = parsed.hsvValue()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // 🔵 SCROLL APENAS NO CONTEÚDO
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(color)
            )

            OutlinedTextField(
                value = hex,
                onValueChange = {
                    hex = it.uppercase()
                    if (hex.matches(Regex("^#?[0-9A-Fa-f]{6}$"))) {
                        updateFromHex(hex)
                    }
                },
                label = { Text("Cor HEX") }
            )

            Text("Selecione a cor (Hue/Saturation)")
            ColorWheel(
                hue = hue,
                saturation = saturation,
                onColorChange = { newHue, newSat ->
                    hue = newHue
                    saturation = newSat
                    hex = "#" + Color.hsv(hue, saturation, value)
                        .toArgb().toUInt().toString(16).takeLast(6)
                },
                modifier = Modifier.size(220.dp)
            )

            Text("Brilho: ${(value * 100).toInt()}%")
            Slider(
                value = value,
                onValueChange = {
                    value = it
                    hex = "#" + Color.hsv(hue, saturation, value)
                        .toArgb().toUInt().toString(16).takeLast(6)
                },
                valueRange = 0.05f..1f
            )
        }

        // 🔵 BOTÕES FIXOS EMBAIXO (TAMANHO NORMAL)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Button(onClick = {
                viewModel.updateTask(
                    task.copy(
                        title = title,
                        description = desc,
                        color = color.toArgb()
                    )
                )
                onBack()
            }) {
                Text("Salvar")
            }

            Button(onClick = {
                viewModel.removeTask(taskId)
                onBack()
            }) {
                Text("Excluir")
            }

            Button(onClick = onBack) {
                Text("Voltar")
            }
        }
    }
}
