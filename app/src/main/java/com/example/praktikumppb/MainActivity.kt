package com.example.praktikumppb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.praktikumppb.ui.theme.PraktikumPPBTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.praktikumppb.viewmodel.FavoritesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PraktikumPPBTheme {
                GameApp()
            }
        }
    }
}

@Composable
fun GameApp() {
    val navController = rememberNavController()

    // Create ONE shared FavoritesViewModel at the Activity scope
    val favoritesViewModel: FavoritesViewModel = viewModel()

    // Bottom bar items (Details is excluded)
    val items = listOf(Screen.Anime, Screen.Trending, Screen.Favorites, Screen.About)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStack?.destination?.route

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            when (screen) {
                                Screen.Anime -> Icon(Icons.Default.Movie, contentDescription = "Anime")
                                Screen.Trending -> Icon(Icons.Default.TrendingUp, contentDescription = "Trending")
                                Screen.Favorites -> Icon(Icons.Default.Favorite, contentDescription = "My Favorites")
                                Screen.About -> Icon(Icons.Default.Info, contentDescription = "About")
                                else -> {}
                            }
                        },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController,
            startDestination = Screen.Anime.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Anime.route) {
                AnimeListScreen(onAnimeClick = { id ->
                    navController.navigate(Screen.Details.createRoute(id))
                })
            }
            composable(Screen.Trending.route) {
                TrendingListScreen(onAnimeClick = { id ->
                    navController.navigate(Screen.Details.createRoute(id))
                })
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    favoritesViewModel = favoritesViewModel,
                    onAnimeClick = { id ->
                        navController.navigate(Screen.Details.createRoute(id))
                    }
                )
            }
            composable(Screen.About.route) {
                AboutScreen()
            }
            composable(
                route = Screen.Details.route,
                arguments = listOf(navArgument(Screen.Details.ARG_ID) { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt(Screen.Details.ARG_ID) ?: return@composable
                AnimeDetailScreen(
                    animeId = id,
                    favoritesViewModel = favoritesViewModel
                )
            }
        }
    }
}