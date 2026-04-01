package com.mvl.app.ui

sealed class Screen(val route: String) {
    object Map : Screen("screen_map")
    object NicknameDetail : Screen("screen_nickname/{slot}") {
        fun createRoute(slot: String) = "screen_nickname/$slot"
    }
    object BookingResult : Screen("screen_booking_result")
    object History : Screen("screen_history")
    object CachedLocations : Screen("screen_cached/{slot}") {
        fun createRoute(slot: String) = "screen_cached/$slot"
    }
}
