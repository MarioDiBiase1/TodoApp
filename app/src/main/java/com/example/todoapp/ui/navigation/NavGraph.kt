package com.example.todoapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todoapp.ui.screens.AddEditTaskScreen
import com.example.todoapp.ui.screens.TaskListScreen
import com.example.todoapp.vm.TaskViewModel

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {

        composable("list") {
            // Ottieni ViewModel tramite Hilt
            val vm: TaskViewModel = hiltViewModel()
            TaskListScreen(
                vm = vm,
                onNavigateToAdd = { navController.navigate("add") },
                onNavigateToEdit = { id -> navController.navigate("edit/$id") }
            )
        }

        composable("add") {
            val vm: TaskViewModel = hiltViewModel()
            AddEditTaskScreen(
                vm = vm,
                onDone = { navController.popBackStack() }
            )
        }

        composable(
            "edit/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vm: TaskViewModel = hiltViewModel()
            val id = backStackEntry.arguments?.getString("taskId")
            AddEditTaskScreen(
                vm = vm,
                taskId = id,
                onDone = { navController.popBackStack() }
            )
        }
    }
}
