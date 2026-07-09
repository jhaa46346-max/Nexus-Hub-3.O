package com.example.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ui.screens.*
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: WorkspaceViewModel,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier.padding(innerPadding)
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(viewModel = viewModel)
        }
        composable(Screen.WorkspaceModes.route) {
            WorkspaceModesScreen(viewModel = viewModel)
        }
        composable(Screen.GoalPlanner.route) {
            GoalPlannerScreen(viewModel = viewModel)
        }
        composable(Screen.StudyAssistant.route) {
            StudyAssistantScreen(viewModel = viewModel)
        }
        composable(Screen.CareerProject.route) {
            CareerProjectScreen(viewModel = viewModel)
        }
        composable(Screen.KnowledgeGraph.route) {
            KnowledgeGraphScreen(viewModel = viewModel)
        }
        composable(Screen.NotesTasks.route) {
            NotesTasksScreen(viewModel = viewModel)
        }
    }
}
