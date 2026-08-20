package com.countryexplorer.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.countryexplorer.app.ui.screens.DetailScreen
import com.countryexplorer.app.ui.screens.HomeScreen
import com.countryexplorer.app.ui.viewmodel.CountryViewModel

/**
 * Navigation Destinations and Route definitions.
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Detail : Screen("detail/{countryCode}") {
        fun createRoute(countryCode: String): String = "detail/$countryCode"
    }
}

/**
 * Main Navigation Graph for Country Explorer.
 */
@Composable
fun CountryNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: CountryViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        // Home Screen Destination
        composable(
            route = Screen.Home.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(350)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(350)
                )
            }
        ) {
            HomeScreen(
                viewModel = viewModel,
                onCountrySelected = { code ->
                    navController.navigate(Screen.Detail.createRoute(code))
                }
            )
        }

        // Country Detail Screen Destination
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("countryCode") {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(350)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(350)
                )
            }
        ) { backStackEntry ->
            val countryCode = backStackEntry.arguments?.getString("countryCode") ?: "CA"
            DetailScreen(
                countryCode = countryCode,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBorderClick = { borderCode ->
                    navController.navigate(Screen.Detail.createRoute(borderCode))
                }
            )
        }
    }
}
