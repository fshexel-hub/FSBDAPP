package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppDatabase
import com.example.data.TournamentRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Room Local Database, DAO, and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TournamentRepository(database.tournamentDao())
        val viewModelFactory = BadmintonViewModelFactory(repository)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val vm: BadmintonViewModel = viewModel(factory = viewModelFactory)
                    BadmintonAppNavigation(viewModel = vm)
                }
            }
        }
    }
}

@Composable
fun BadmintonAppNavigation(viewModel: BadmintonViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToPlayers = {
                    navController.navigate(Screen.Players.route)
                },
                onNavigateToTournament = { id ->
                    navController.navigate(Screen.Tournament.createRoute(id))
                }
            )
        }

        composable(Screen.Players.route) {
            PlayersScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToTournament = { id ->
                    navController.navigate(Screen.Tournament.createRoute(id)) {
                        popUpTo(Screen.Players.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Tournament.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            TournamentScreen(
                viewModel = viewModel,
                tournamentId = id,
                onNavigateBack = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToScoreEntry = { matchId ->
                    navController.navigate(Screen.ScoreEntry.createRoute(matchId))
                }
            )
        }

        composable(
            route = Screen.ScoreEntry.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: 0
            ScoreEntryScreen(
                viewModel = viewModel,
                matchId = matchId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
