package com.happypuppy.toastmasterstimer

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.happypuppy.toastmasterstimer.data.preferences.AppTheme
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val dataStoreManager: DataStoreManager by inject()
    private val startup = StartupTheme()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must run before super.onCreate. Keeps the system splash on screen until DataStore
        // resolves the stored theme (or the 2s safety timeout fires), so the first frame uses it.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !startup.isResolved }
        enableEdgeToEdge()

        lifecycleScope.launch {
            startup.collectFrom(
                themeSource = dataStoreManager.themeFlow,
                dynamicColorSource = dataStoreManager.dynamicColorEnabledFlow
            )
        }

        setContent {
            val startupState by startup.state.collectAsState()
            val resolvedState = startupState ?: return@setContent
            val resolvedTheme = resolvedState.theme
            val resolvedDynamicColor = resolvedState.dynamicColorEnabled
            val isSystemDark = isSystemInDarkTheme()
            val useDarkTheme = when (resolvedTheme) {
                AppTheme.SYSTEM_DEFAULT -> isSystemDark
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }

            DisposableEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { useDarkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        LIGHT_SCRIM,
                        DARK_SCRIM
                    ) { useDarkTheme }
                )
                onDispose {}
            }

            SimpleSpeechTimerApp(
                themePreference = resolvedTheme,
                dynamicColor = resolvedDynamicColor
            )
        }
    }

    companion object {
        // Default scrims recommended by AndroidX Activity for edge-to-edge 3-button nav bars.
        private val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        private val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
