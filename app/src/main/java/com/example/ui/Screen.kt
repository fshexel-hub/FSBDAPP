package com.example.ui

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Players : Screen("players")
    object Tournament : Screen("tournament_dashboard/{id}") {
        fun createRoute(id: Int) = "tournament_dashboard/$id"
    }
    object ScoreEntry : Screen("score_entry/{matchId}") {
        fun createRoute(matchId: Int) = "score_entry/$matchId"
    }
}
