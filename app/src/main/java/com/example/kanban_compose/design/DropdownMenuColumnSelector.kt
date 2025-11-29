package com.example.kanban_compose.design

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.kanban_compose.model.Column

@Composable
fun DropdownMenuColumnSelector(
    columns: List<Column>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(onClick = { expanded = true }) {
            Text(columns.find { it.id == selected }?.name ?: "Selecione")
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            columns.forEach { col ->
                DropdownMenuItem(
                    text = { Text(col.name) },
                    onClick = {
                        onSelect(col.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
