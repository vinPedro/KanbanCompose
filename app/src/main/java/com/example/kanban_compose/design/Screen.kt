package com.example.kanban_compose.design

sealed class Screen(val route: String) {
    object KanbanBoard : Screen("board")
    object ColumnDetailScreen : Screen("columnDetail/{columnId}") {
        fun createRoute(id: String) = "columnDetail/$id"
    }
    object TaskDetailScreen : Screen("taskDetail/{taskId}") {
        fun createRoute(id: String) = "taskDetail/$id"
    }
}
