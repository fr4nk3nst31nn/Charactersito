package com.example.charactersito.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.charactersito.view.HomeScreen
import com.example.charactersito.view.ProfileScreen
import com.example.charactersito.viewmodel.HomeViewModel
import com.example.charactersito.viewmodel.ProfileViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Profile : Screen("profile")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                onAddCharacter = {
                    navController.navigate("${Screen.Profile.route}/-1")
                },
                onCharacterClick = { characterId ->
                    navController.navigate("${Screen.Profile.route}/$characterId")
                }
            )
        }

        composable(
            route = "${Screen.Profile.route}/{characterId}",
            arguments = listOf(navArgument("characterId") { type = NavType.IntType })
        ) { backStackEntry ->

            val characterId = backStackEntry.arguments?.getInt("characterId") ?: -1
            val profileViewModel: ProfileViewModel = viewModel(
                viewModelStoreOwner = backStackEntry
            )
            LaunchedEffect(key1 = characterId) {
                profileViewModel.loadProfile(characterId)
            }

            ProfileScreen(
                viewModel = profileViewModel,
                onSave = { navController.popBackStack() },
                onDelete = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
