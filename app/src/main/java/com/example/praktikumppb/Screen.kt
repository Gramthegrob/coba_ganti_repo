package com.example.praktikumppb

sealed class Screen(val route: String, val title: String) {
    object Anime : Screen("anime", "Anime")
    object Trending : Screen("trending", "Trending")
    object Favorites : Screen("favorites", "My Favorites")
    object About : Screen("about", "About")

    // Not in bottom bar: detail screen with argument
    object Details : Screen("details/{id}", "Details") {
        fun createRoute(id: Int) = "details/$id"
        const val ARG_ID = "id"
    }
}