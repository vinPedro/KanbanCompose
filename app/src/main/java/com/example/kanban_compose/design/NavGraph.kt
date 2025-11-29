package com.example.kanban_compose.design

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavHostController
import com.example.kanban_compose.data.KanbanViewModel

@Composable
fun NavGraph(navController: NavHostController, viewModel: KanbanViewModel) {
    NavHost(
        navController = navController,
        startDestination = Screen.KanbanBoard.route
    ) {
        composable(Screen.KanbanBoard.route) {
            KanbanBoard(
                viewModel = viewModel,
                navController = navController,
                onOpenTask = { id ->
                    navController.navigate(Screen.TaskDetailScreen.createRoute(id))
                }
            )
        }

        composable(
            Screen.TaskDetailScreen.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { entry ->
            TaskDetailScreen(
                taskId = entry.arguments?.getString("taskId")!!,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Screen.ColumnDetailScreen.route,
            arguments = listOf(navArgument("columnId") { type = NavType.StringType })
        ) { entry ->
            ColumnDetailScreen(
                columnId = entry.arguments?.getString("columnId")!!,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
