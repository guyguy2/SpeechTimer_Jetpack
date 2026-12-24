package com.happypuppy.toastmasterstimer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.happypuppy.toastmasterstimer.data.preferences.AppTheme
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import com.happypuppy.toastmasterstimer.navigation.Screen
import com.happypuppy.toastmasterstimer.navigation.Screen.SavedDataScreen
import com.happypuppy.toastmasterstimer.navigation.SpeechTimerNavigationShell
import com.happypuppy.toastmasterstimer.navigation.TimerRoute
import com.happypuppy.toastmasterstimer.ui.screens.AboutScreen
import com.happypuppy.toastmasterstimer.ui.screens.MainScreen
import com.happypuppy.toastmasterstimer.ui.screens.SavedDataScreen
import com.happypuppy.toastmasterstimer.ui.screens.SettingsScreen
import com.happypuppy.toastmasterstimer.ui.screens.SpeechTimePicker
import com.happypuppy.toastmasterstimer.ui.screens.SpeechTimerViewModel
import com.happypuppy.toastmasterstimer.ui.screens.TimerScreen
import com.happypuppy.toastmasterstimer.ui.screens.TimerViewModel
import com.happypuppy.toastmasterstimer.ui.theme.SimpleSpeechTimerTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Shared Compose Multiplatform root used by iOS (`MainViewController`) and standalone entry points.
 */
@Composable
fun SimpleSpeechTimerApp(
    dataStoreManager: DataStoreManager = koinInject()
) {
    val theme by dataStoreManager.themeFlow.collectAsState(initial = AppTheme.SYSTEM_DEFAULT)
    val dynamicColor by dataStoreManager.dynamicColorEnabledFlow.collectAsState(initial = false)
    SimpleSpeechTimerApp(
        themePreference = theme,
        dynamicColor = dynamicColor
    )
}

/**
 * Shared Compose Multiplatform root accepting pre-resolved theme preferences (used by Android
 * `MainActivity` after holding the system splash screen until DataStore emits).
 */
@Composable
fun SimpleSpeechTimerApp(
    themePreference: AppTheme,
    dynamicColor: Boolean
) {
    val speechTimerViewModel = koinViewModel<SpeechTimerViewModel>()
    SimpleSpeechTimerTheme(
        themePreference = themePreference,
        dynamicColor = dynamicColor
    ) {
        val navController = rememberNavController()
        SpeechTimerNavigationShell(navController = navController) {
            NavGraph(navController = navController, koinViewModel = speechTimerViewModel)
        }
    }
}

@Composable
fun NavGraph(navController: NavHostController, koinViewModel: SpeechTimerViewModel) {
    NavHost(navController = navController, startDestination = Screen.Main.route) {
        composable(Screen.Main.route) {
            MainScreen(navController = navController, viewModel = koinViewModel)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }
        composable(Screen.About.route) {
            AboutScreen(onNavigateBack = { navController.navigateUp() })
        }
        composable<TimerRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<TimerRoute>()
            val timerViewModel = koinViewModel<TimerViewModel>(viewModelStoreOwner = backStackEntry)

            TimerScreen(
                navController = navController,
                route = route,
                viewModel = koinViewModel,
                timerViewModel = timerViewModel
            )
        }
        composable(Screen.CustomSpeechScreen.route) {
            SpeechTimePicker(navController = navController)
        }
        composable(SavedDataScreen.route) {
            SavedDataScreen(navController, koinViewModel)
        }
    }
}
