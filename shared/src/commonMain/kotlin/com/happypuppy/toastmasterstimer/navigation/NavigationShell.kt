package com.happypuppy.toastmasterstimer.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.nav_custom
import com.happypuppy.toastmasterstimer.resources.nav_saved_data
import com.happypuppy.toastmasterstimer.resources.nav_speeches
import com.happypuppy.toastmasterstimer.resources.podium_24px
import com.happypuppy.toastmasterstimer.resources.timer_24px
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private data class TopLevelTab(
    val route: String,
    val labelRes: StringResource
)

private val topLevelTabs = listOf(
    TopLevelTab(Screen.Main.route, Res.string.nav_speeches),
    TopLevelTab(Screen.CustomSpeechScreen.route, Res.string.nav_custom),
    TopLevelTab(Screen.SavedDataScreen.route, Res.string.nav_saved_data)
)

private val topLevelRoutes = topLevelTabs.mapTo(mutableSetOf()) { it.route }

@Composable
fun SpeechTimerNavigationShell(
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Main.route
    val showNavigationSuite = currentRoute in topLevelRoutes
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val layoutType = if (showNavigationSuite) {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    } else {
        NavigationSuiteType.None
    }

    val tabItems = topLevelTabs.map { tab -> tab to stringResource(tab.labelRes) }

    NavigationSuiteScaffold(
        layoutType = layoutType,
        navigationSuiteItems = {
            tabItems.forEach { (tab, label) ->
                item(
                    selected = currentRoute == tab.route,
                    onClick = {
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo(Screen.Main.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        when (tab.route) {
                            Screen.Main.route -> Icon(
                                painter = painterResource(Res.drawable.podium_24px),
                                contentDescription = null
                            )
                            Screen.CustomSpeechScreen.route -> Icon(
                                painter = painterResource(Res.drawable.timer_24px),
                                contentDescription = null
                            )
                            else -> Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null
                            )
                        }
                    },
                    label = { Text(label) }
                )
            }
        }
    ) {
        content()
    }
}
