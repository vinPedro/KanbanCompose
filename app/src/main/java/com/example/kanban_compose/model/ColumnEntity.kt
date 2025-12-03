package com.example.kanban_compose.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "columns")
data class ColumnEntity(
    @PrimaryKey val id: String,
    val name: String,
    val color: Int
)
