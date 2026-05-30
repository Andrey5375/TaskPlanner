package com.example.taskplannerapp.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskplannerapp.data.local.TokenStorage
import com.example.taskplannerapp.domain.model.Task
import com.example.taskplannerapp.presentation.auth.LoginScreen
import com.example.taskplannerapp.presentation.tasks.AddEditTaskScreen
import com.example.taskplannerapp.presentation.tasks.TaskListScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson

object Routes {
    const val LOGIN = "login"
    const val TASK_LIST = "task_list"
    const val ADD_TASK = "add_task"
    const val EDIT_TASK = "edit_task/{taskJson}"
}

@Composable
fun AppNavigation(context: Context) {
    val navController = rememberNavController()
    val isLoggedIn = TokenStorage.getToken(context) != null &&
            FirebaseAuth.getInstance().currentUser != null
    val startDestination = if (isLoggedIn) Routes.TASK_LIST else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.TASK_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.TASK_LIST) { entry ->
            // Получаем сигнал обновления от экрана добавления/редактирования
            val shouldRefresh by entry.savedStateHandle
                .getStateFlow("shouldRefresh", false)
                .collectAsState()

            TaskListScreen(
                shouldRefresh = shouldRefresh,
                onRefreshHandled = {
                    entry.savedStateHandle["shouldRefresh"] = false
                },
                onAddTask = { navController.navigate(Routes.ADD_TASK) },
                onEditTask = { task ->
                    val taskJson = Gson().toJson(task)
                    navController.navigate("edit_task/$taskJson")
                },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    TokenStorage.clearToken(context)
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.TASK_LIST) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ADD_TASK) {
            AddEditTaskScreen(
                existingTask = null,
                onSaved = {
                    // Сигнализируем списку задач что нужно обновиться
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("shouldRefresh", true)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT_TASK,
            arguments = listOf(navArgument("taskJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskJson = backStackEntry.arguments?.getString("taskJson") ?: ""
            val task = Gson().fromJson(taskJson, Task::class.java)
            AddEditTaskScreen(
                existingTask = task,
                onSaved = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("shouldRefresh", true)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
