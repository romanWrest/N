package com.emotional.diary.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.emotional.diary.ui.screen.*

/**
 * Маршруты навигации
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object ArtifactCreate : Screen("artifact/create")
    object ArtifactEdit : Screen("artifact/edit/{artifactId}") {
        fun createRoute(artifactId: String) = "artifact/edit/$artifactId"
    }
    object ArtifactDetail : Screen("artifact/detail/{artifactId}") {
        fun createRoute(artifactId: String) = "artifact/detail/$artifactId"
    }
    object ArtifactList : Screen("artifact/list")
    object Statistics : Screen("statistics")
    object Profile : Screen("profile")
    object Calendar : Screen("calendar")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Авторизация
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }

        // Главный экран
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToArtifactCreate = {
                    navController.navigate(Screen.ArtifactCreate.route)
                },
                onNavigateToArtifactDetail = { artifactId ->
                    navController.navigate(Screen.ArtifactDetail.createRoute(artifactId))
                },
                onNavigateToArtifactList = {
                    navController.navigate(Screen.ArtifactList.route)
                },
                onNavigateToCalendar = {
                    navController.navigate(Screen.Calendar.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onNavigateToStatistics = {
                    navController.navigate(Screen.Statistics.route)
                }
            )
        }

        // Создание артефакта
        composable(Screen.ArtifactCreate.route) {
            ArtifactCreateScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onArtifactCreated = {
                    navController.popBackStack()
                }
            )
        }

        // Редактирование артефакта
        composable(
            route = Screen.ArtifactEdit.route,
            arguments = listOf(navArgument("artifactId") { type = NavType.StringType })
        ) { backStackEntry ->
            val artifactId = backStackEntry.arguments?.getString("artifactId") ?: return@composable
            ArtifactEditScreen(
                artifactId = artifactId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onArtifactUpdated = {
                    navController.popBackStack()
                }
            )
        }

        // Детали артефакта
        composable(
            route = Screen.ArtifactDetail.route,
            arguments = listOf(navArgument("artifactId") { type = NavType.StringType })
        ) { backStackEntry ->
            val artifactId = backStackEntry.arguments?.getString("artifactId") ?: return@composable
            ArtifactDetailScreen(
                artifactId = artifactId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = {
                    navController.navigate(Screen.ArtifactEdit.createRoute(artifactId))
                }
            )
        }

        // Список артефактов
        composable(Screen.ArtifactList.route) {
            ArtifactListScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToArtifactDetail = { artifactId ->
                    navController.navigate(Screen.ArtifactDetail.createRoute(artifactId))
                }
            )
        }

        // Статистика
        composable(Screen.Statistics.route) {
            StatisticsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Профиль
        composable(Screen.Profile.route) {
            ProfileScreen(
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

        // Календарь
        composable(Screen.Calendar.route) {
            CalendarScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToArtifactDetail = { artifactId ->
                    navController.navigate(Screen.ArtifactDetail.createRoute(artifactId))
                }
            )
        }
    }
}
