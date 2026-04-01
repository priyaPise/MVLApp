package com.mvl.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mvl.app.ui.Screen
import com.mvl.app.ui.SharedViewModel
import com.mvl.app.ui.screen1.MapScreen
import com.mvl.app.ui.screen2.NicknameScreen
import com.mvl.app.ui.screen3.BookingResultScreen
import com.mvl.app.ui.screen4.HistoryScreen
import com.mvl.app.ui.screen5.CachedLocationsScreen
import com.mvl.app.ui.theme.MVLTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MVLTheme {
                val navController = rememberNavController()
                val sharedViewModel: SharedViewModel = hiltViewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Map.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Map.route) {
                            MapScreen(
                                viewModel = sharedViewModel,
                                onLabelClick = { slot ->
                                    navController.navigate(Screen.NicknameDetail.createRoute(slot))
                                },
                                onNavigateToScreen5 = { slot ->
                                    navController.navigate(Screen.CachedLocations.createRoute(slot))
                                },
                                onBook = {
                                    sharedViewModel.book()
                                    navController.navigate(Screen.BookingResult.route)
                                }
                            )
                        }

                        composable(Screen.NicknameDetail.route) { backStackEntry ->
                            val slot = backStackEntry.arguments?.getString("slot") ?: "A"
                            NicknameScreen(
                                slot = slot,
                                viewModel = sharedViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.BookingResult.route) {
                            BookingResultScreen(
                                viewModel = sharedViewModel,
                                onNavigateToHistory = {
                                    navController.navigate(Screen.History.route)
                                },
                                onBack = {
                                    sharedViewModel.resetToInitial()
                                    navController.popBackStack(Screen.Map.route, inclusive = false)
                                }
                            )
                        }

                        composable(Screen.History.route) {
                            HistoryScreen(
                                viewModel = sharedViewModel,
                                onItemClick = { book ->
                                    sharedViewModel.restoreFromHistory(book)
                                    navController.popBackStack(Screen.Map.route, inclusive = false)
                                }
                            )
                        }

                        composable(Screen.CachedLocations.route) { backStackEntry ->
                            val slot = backStackEntry.arguments?.getString("slot") ?: "A"
                            CachedLocationsScreen(
                                slot = slot,
                                viewModel = sharedViewModel,
                                onLocationSelected = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
