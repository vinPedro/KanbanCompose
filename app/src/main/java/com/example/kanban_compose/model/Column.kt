package com.example.kanban_compose.model

import java.util.UUID

data class Column(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Int,
    val tasks: MutableList<Task> = mutableListOf()
)
