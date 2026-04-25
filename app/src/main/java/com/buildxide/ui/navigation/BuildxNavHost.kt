package com.buildxide.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.buildxide.ui.screens.LoginScreen
import com.buildxide.ui.screens.HomeScreen
import com.buildxide.ui.screens.RepoListScreen
import com.buildxide.ui.screens.EditorScreen
import com.buildxide.ui.screens.BuildScreen
import com.buildxide.ui.screens.SettingsScreen
import com.buildxide.ui.viewmodel.AuthViewModel
import com.buildxide.ui.viewmodel.EditorViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object RepoList : Screen("repo_list")
    object Editor : Screen("editor/{owner}/{repo}/{branch}/{filePath}") {
        fun createRoute(owner: String, repo: String, branch: String, filePath: String): String {
            return "editor/$owner/$repo/$branch/${filePath.replace("/", "_SLASH_")}"
        }
        fun parseRoute(route: String): Map<String, String> {
            val parts = route.split("/")
            val filePath = parts.getOrNull(4)?.replace("_SLASH_", "/") ?: ""
            return mapOf(
                "owner" to parts.getOrNull(1).orEmpty(),
                "repo" to parts.getOrNull(2).orEmpty(),
                "branch" to parts.getOrNull(3).orEmpty(),
                "filePath" to filePath
            )
        }
    }
    object Build : Screen("build/{owner}/{repo}/{runId}") {
        fun createRoute(owner: String, repo: String, runId: String): String {
            return "build/$owner/$repo/$runId"
        }
    }
    object Settings : Screen("settings")
}

@Composable
fun BuildxNavHost(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.authState.collectAsState()

    val startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToRepos = {
                    navController.navigate(Screen.RepoList.route)
                },
                onNavigateToEditor = { owner, repo, branch, filePath ->
                    navController.navigate(Screen.Editor.createRoute(owner, repo, branch, filePath))
                },
                onNavigateToBuild = { owner, repo, runId ->
                    navController.navigate(Screen.Build.createRoute(owner, repo, runId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.RepoList.route) {
            RepoListScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRepoSelected = { owner, repo, branch ->
                    navController.navigate(Screen.Editor.createRoute(owner, repo, branch, ""))
                }
            )
        }

        composable(
            route = Screen.Editor.route,
            arguments = listOf(
                navArgument("owner") { type = NavType.StringType },
                navArgument("repo") { type = NavType.StringType },
                navArgument("branch") { type = NavType.StringType },
                navArgument("filePath") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val owner = backStackEntry.arguments?.getString("owner").orEmpty()
            val repo = backStackEntry.arguments?.getString("repo").orEmpty()
            val branch = backStackEntry.arguments?.getString("branch").orEmpty()
            val filePath = backStackEntry.arguments?.getString("filePath").orEmpty()

            EditorScreen(
                owner = owner,
                repo = repo,
                branch = branch,
                initialFilePath = filePath,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToBuild = { runId ->
                    navController.navigate(Screen.Build.createRoute(owner, repo, runId))
                }
            )
        }

        composable(
            route = Screen.Build.route,
            arguments = listOf(
                navArgument("owner") { type = NavType.StringType },
                navArgument("repo") { type = NavType.StringType },
                navArgument("runId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val owner = backStackEntry.arguments?.getString("owner").orEmpty()
            val repo = backStackEntry.arguments?.getString("repo").orEmpty()
            val runId = backStackEntry.arguments?.getString("runId").orEmpty()

            BuildScreen(
                owner = owner,
                repo = repo,
                runId = runId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
