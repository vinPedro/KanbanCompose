package com.example.kanban_compose.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

@Composable
fun AddColumnDialog(
    onSave: (String, Int) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }

    var hue by remember { mutableStateOf(210f) }
    var saturation by remember { mutableStateOf(0.8f) }
    var value by remember { mutableStateOf(0.9f) }

    val color = Color.hsv(hue, saturation, value)
    var hex by remember { mutableStateOf("#${color.toArgb().toUInt().toString(16).takeLast(6)}") }

    fun updateFromHex(hexValue: String) {
        runCatching {
            val parsed = Color(android.graphics.Color.parseColor(hexValue))
            hue = parsed.hsvHue()
            saturation = parsed.hsvSaturation()
            value = parsed.hsvValue()
        }
    }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Nova Coluna") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") }
                )

                Spacer(Modifier.height(16.dp))

                // Preview grande
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(color)
                )

                Spacer(Modifier.height(16.dp))

                // HEX INPUT
                OutlinedTextField(
                    value = hex,
                    onValueChange = {
                        hex = it.uppercase()
                        if (it.matches(Regex("^#?[0-9A-Fa-f]{6}$"))) {
                            updateFromHex(hex)
                        }
                    },
                    label = { Text("Cor HEX") }
                )

                Spacer(Modifier.height(16.dp))

                Text("Selecione a cor (Hue/Saturation)")
                ColorWheel(
                    hue = hue,
                    saturation = saturation,
                    onColorChange = { newHue, newSaturation ->
                        hue = newHue
                        saturation = newSaturation
                        hex = "#${Color.hsv(hue, saturation, value)
                            .toArgb().toUInt().toString(16).takeLast(6)}"
                    },
                    modifier = Modifier.size(220.dp)
                )

                Spacer(Modifier.height(12.dp))

                Text("Brilho: ${(value * 100).toInt()}%")
                Slider(
                    value = value,
                    onValueChange = {
                        value = it
                        hex = "#${Color.hsv(hue, saturation, value)
                            .toArgb().toUInt().toString(16).takeLast(6)}"
                    },
                    valueRange = 0.05f..1f
                )
            }
        },

        confirmButton = {
            Button(onClick = { onSave(name, color.toArgb()) }) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Button(onClick = onCancel) { Text("Cancelar") }
        }
    )
}
