package com.example.kanban_compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.kanban_compose.data.KanbanViewModel
import com.example.kanban_compose.design.KanbanApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            val vm: KanbanViewModel = hiltViewModel()

            MaterialTheme {
                KanbanApp(viewModel = vm)
            }
        }
    }
}
