package com.happypuppy.toastmasterstimer.navigation

sealed class Screen(val route: String) {
    object Main : Screen("main_screen")
    object Settings : Screen("settings_screen")
    object CustomSpeechScreen : Screen("custom_speech_screen")
    object SavedDataScreen : Screen("saved_data_screen")
    object About : Screen("about_screen")
}
