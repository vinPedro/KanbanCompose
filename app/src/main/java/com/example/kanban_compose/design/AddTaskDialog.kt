package com.example.kanban_compose.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.kanban_compose.model.Column
import com.example.kanban_compose.model.Task

@Composable
fun AddTaskDialog(
    columns: List<Column>,
    onSave: (String, Task) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var selectedColumn by remember { mutableStateOf(columns.firstOrNull()?.id ?: "") }

    var hue by remember { mutableStateOf(210f) }
    var saturation by remember { mutableStateOf(0.8f) }
    var value by remember { mutableStateOf(0.9f) }

    val color = Color.hsv(hue, saturation, value)
    var hex by remember {
        mutableStateOf("#${color.toArgb().toUInt().toString(16).takeLast(6)}")
    }

    fun updateFromHex(valueHex: String) {
        runCatching {
            val parsed = Color(android.graphics.Color.parseColor(valueHex))
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(parsed.toArgb(), hsv)

            hue = hsv[0]
            saturation = hsv[1]
            value = hsv[2]
        }
    }

    val hasColumns = columns.isNotEmpty()

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Nova Tarefa") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                if (!hasColumns) {
                    Text(
                        "Não é possível adicionar tarefas porque não há colunas criadas.",
                        color = Color.Red
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    enabled = hasColumns
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição") },
                    enabled = hasColumns
                )

                Spacer(Modifier.height(16.dp))

                Text("Cor selecionada")
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(color)
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = hex,
                    onValueChange = {
                        val formatted = it.uppercase()
                        hex = formatted
                        if (formatted.matches(Regex("^#?[0-9A-F]{6}$"))) {
                            updateFromHex(formatted)
                        }
                    },
                    label = { Text("Cor (HEX)") },
                    enabled = hasColumns
                )

                Spacer(Modifier.height(12.dp))

                Text("Cor (Hue / Saturação)")
                ColorWheel(
                    hue = hue,
                    saturation = saturation,
                    onColorChange = { newHue, newSaturation ->
                        hue = newHue
                        saturation = newSaturation
                        hex = "#${Color.hsv(hue, saturation, value).toArgb().toUInt().toString(16).takeLast(6)}"
                    },
                    modifier = Modifier.size(200.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text("Brilho: ${(value * 100).toInt()}%")
                Slider(
                    value = value,
                    onValueChange = {
                        value = it
                        hex = "#${Color.hsv(hue, saturation, value).toArgb().toUInt().toString(16).takeLast(6)}"
                    },
                    valueRange = 0.05f..1f,
                    enabled = hasColumns
                )

                Spacer(Modifier.height(16.dp))

                Text("Coluna")
                if (hasColumns) {
                    DropdownMenuColumnSelector(
                        columns,
                        selectedColumn,
                        onSelect = { selectedColumn = it }
                    )
                } else {
                    Text(
                        "Nenhuma coluna disponível",
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            val canSave = hasColumns && title.isNotBlank()
            Button(
                onClick = {
                    onSave(
                        selectedColumn,
                        Task(
                            title = title,
                            description = description,
                            color = color.toArgb()
                        )
                    )
                },
                enabled = hasColumns
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Button(onClick = onCancel) { Text("Cancelar") }
        }
    )
}
