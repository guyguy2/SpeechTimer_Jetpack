package com.happypuppy.toastmasterstimer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.toastmasterstimer.data.preferences.AppTheme
import com.happypuppy.toastmasterstimer.ui.screens.SettingsScreenContent
import com.happypuppy.toastmasterstimer.ui.theme.SimpleSpeechTimerTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsIconsTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun settingsSwitchesAndTestVibrationButtonMeetTouchTargetsAndToggle() {
        var soundOn by mutableStateOf(false)
        var vibrationOn by mutableStateOf(true)
        var keepScreenOn by mutableStateOf(true)
        var dynamicColor by mutableStateOf(false)
        var testVibrated = false

        rule.setContent {
            SimpleSpeechTimerTheme(themePreference = AppTheme.LIGHT, dynamicColor = false) {
                SettingsScreenContent(
                    currentTheme = AppTheme.SYSTEM_DEFAULT,
                    dynamicColorEnabled = dynamicColor,
                    keepScreenOnEnabled = keepScreenOn,
                    vibrationEnabled = vibrationOn,
                    soundEnabled = soundOn,
                    isSoundPlaying = false,
                    onNavigateBack = {},
                    onThemeSelect = {},
                    onDynamicColorChange = { dynamicColor = it },
                    onKeepScreenOnChange = { keepScreenOn = it },
                    onVibrationChange = { vibrationOn = it },
                    onSoundChange = { soundOn = it },
                    onTestVibration = { testVibrated = true },
                    onTestSound = {},
                    onStopSound = {},
                    onRateApp = {},
                    onOpenAbout = {},
                    supportsDynamicColor = true,
                )
            }
        }

        rule.onNodeWithText("Dynamic color")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertIsOff()

        rule.onNodeWithText("Keep screen on")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertIsOn()

        val vibrationRow = rule.onNodeWithText("Vibration")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertIsOn()
        vibrationRow.performClick()
        rule.waitForIdle()
        assertEquals(false, vibrationOn)
        vibrationRow.assertIsOff()

        val soundRow = rule.onNodeWithText("Sound")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertIsOff()
        soundRow.performClick()
        rule.waitForIdle()
        assertEquals(true, soundOn)
        soundRow.assertIsOn()

        rule.onNodeWithText("Test vibration")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertEquals(true, testVibrated)
    }
}
