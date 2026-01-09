package com.example.kanban_compose.data

data class TaskDto(
    val id: String,
    val title: String,
    val description: String,
    val color: Int,
    val columnId: String
)