package com.example.kanban_compose.model

import java.util.UUID

data class Task(
    val id: String = "",
    val title: String,
    val description: String,
    val color: Int
)
