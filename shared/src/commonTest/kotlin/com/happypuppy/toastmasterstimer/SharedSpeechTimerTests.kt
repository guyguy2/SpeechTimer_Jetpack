package com.happypuppy.toastmasterstimer

import androidx.lifecycle.SavedStateHandle
import com.happypuppy.toastmasterstimer.alert.AlertPlayer
import com.happypuppy.toastmasterstimer.alert.AlertVibration
import com.happypuppy.toastmasterstimer.alert.dispatchPhaseAlert
import com.happypuppy.toastmasterstimer.data.database.repository.APP_DATABASE_NAME
import com.happypuppy.toastmasterstimer.data.database.repository.Speaker
import com.happypuppy.toastmasterstimer.data.preferences.AppTheme
import com.happypuppy.toastmasterstimer.data.preferences.SETTINGS_DATASTORE_NAME
import com.happypuppy.toastmasterstimer.data.repository.DateConverters
import com.happypuppy.toastmasterstimer.model.SpeechType
import com.happypuppy.toastmasterstimer.navigation.TimerRoute
import com.happypuppy.toastmasterstimer.ui.screens.SortOption
import com.happypuppy.toastmasterstimer.ui.screens.SpeakerShareLabels
import com.happypuppy.toastmasterstimer.ui.screens.TimerViewModel
import com.happypuppy.toastmasterstimer.ui.screens.formatAllSpeakersShareText
import com.happypuppy.toastmasterstimer.ui.screens.formatTargetRangeMinutes
import com.happypuppy.toastmasterstimer.ui.screens.sortSpeakers
import com.happypuppy.toastmasterstimer.util.CustomSpeechRange
import com.happypuppy.toastmasterstimer.util.TimerPhase
import com.happypuppy.toastmasterstimer.util.TimerThresholds
import com.happypuppy.toastmasterstimer.util.formatTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class SharedSpeechTimerTests {

    @Test
    fun storageNames_matchAndroidUpgradeContract() {
        assertEquals("app_database", APP_DATABASE_NAME)
        assertEquals("settings", SETTINGS_DATASTORE_NAME)
    }

    @Test
    fun dateConverters_roundTripInstantAndNull() {
        val converters = DateConverters()
        val epochMs = 1_763_848_608_123L
        val instant = converters.fromTimestamp(epochMs)
        assertEquals(Instant.fromEpochMilliseconds(epochMs), instant)
        assertEquals(epochMs, converters.dateToTimestamp(instant))
        assertNull(converters.fromTimestamp(null))
        assertNull(converters.dateToTimestamp(null))
    }

    @Test
    fun timerThresholds_andFormatTime_workInCommonKmp() {
        val thresholds = TimerThresholds(minMinutes = 5, maxMinutes = 7)
        assertEquals(300, thresholds.greenSeconds)
        assertEquals(360, thresholds.yellowSeconds)
        assertEquals(420, thresholds.redSeconds)
        assertEquals(TimerPhase.BEFORE_GREEN, thresholds.phaseAt(299))
        assertEquals(TimerPhase.GREEN, thresholds.phaseAt(300))
        assertEquals(TimerPhase.YELLOW, thresholds.phaseAt(360))
        assertEquals(TimerPhase.RED, thresholds.phaseAt(420))
        assertEquals("00:00", formatTime(-10))
        assertEquals("05:09", formatTime(309))
    }

    @Test
    fun customSpeechRange_clampsBounds() {
        val coerced = CustomSpeechRange.coerceRange(minMinutes = 60, maxMinutes = 10)
        assertEquals(59, coerced.minMinutes)
        assertEquals(60, coerced.maxMinutes)
    }

    @Test
    fun alertDispatch_routesRedPhaseAndRespectsFlags() {
        val calls = mutableListOf<String>()
        val fakePlayer = object : AlertPlayer {
            override val isSoundPlaying: StateFlow<Boolean> = MutableStateFlow(false)
            override fun vibrate(vibration: AlertVibration) {
                calls += "vibrate:${vibration.name}"
            }
            override fun playSound() {
                calls += "sound:default"
            }
            override fun playPhaseSound(phase: TimerPhase) {
                calls += "sound:${phase.name}"
            }
            override fun stopSound() {
                calls += "stop"
            }
        }

        dispatchPhaseAlert(fakePlayer, TimerPhase.GREEN, vibrationEnabled = true, soundEnabled = true)
        dispatchPhaseAlert(fakePlayer, TimerPhase.RED, vibrationEnabled = true, soundEnabled = true)
        dispatchPhaseAlert(fakePlayer, TimerPhase.YELLOW, vibrationEnabled = false, soundEnabled = false)

        assertEquals(
            listOf(
                "vibrate:PHASE_CHANGE",
                "sound:GREEN",
                "vibrate:RED_PHASE",
                "sound:RED"
            ),
            calls
        )
    }

    @Test
    fun shareFormatting_andSorting_workWithoutJvmLocaleApis() {
        val s1 = Speaker(
            id = 1,
            name = "Zoe",
            speechType = SpeechType.TABLE_TOPICS.label,
            duration = "01:45",
            createdAt = Instant.fromEpochMilliseconds(2_000L),
            speechTypeId = SpeechType.TABLE_TOPICS.id,
            minSeconds = 60,
            maxSeconds = 120,
            phaseReached = TimerPhase.YELLOW.name
        )
        val s2 = Speaker(
            id = 2,
            name = "Amy",
            speechType = SpeechType.SPEECH.label,
            duration = "06:10",
            createdAt = Instant.fromEpochMilliseconds(1_000L),
            speechTypeId = SpeechType.SPEECH.id,
            minSeconds = 300,
            maxSeconds = 420,
            phaseReached = TimerPhase.GREEN.name
        )

        assertEquals(listOf("Amy", "Zoe"), sortSpeakers(listOf(s1, s2), SortOption.NAME_ASC).map { it.name })
        assertEquals("1\u20132", formatTargetRangeMinutes(60, 120))

        val labels = SpeakerShareLabels(
            header = "Header",
            footerSingle = "Footer",
            footerAll = "Footer",
            nameFormat = "Name: %1\$s",
            speechTypeFormat = "Type: %1\$s",
            targetRangeFormat = "Range: %1\$s min",
            durationFormat = "Duration: %1\$s",
            phaseFormat = "Phase: %1\$s",
            recordedOnFormat = "Date: %1\$s",
            phaseLabels = mapOf(TimerPhase.YELLOW to "Yellow")
        )
        val text = formatAllSpeakersShareText(listOf(s1), { "Dec 18, 2026" }, labels)
        assertEquals(
            "Header\n\nName: Zoe\nType: TABLE TOPICS\nRange: 1\u20132 min\nDuration: 01:45\nPhase: Yellow\nDate: Dec 18, 2026\n\nFooter",
            text
        )
    }

    @Test
    fun timerRoute_andThemeParsing_workInCommonKmp() {
        val route = TimerRoute(SpeechType.ICE_BREAKER.id, 4, 6)
        assertEquals(SpeechType.ICE_BREAKER, route.speechType)
        assertEquals("ICE BREAKER (4 TO 6 MIN)", route.title)
        assertEquals(AppTheme.DARK, AppTheme.fromString("dark"))
        assertEquals(AppTheme.SYSTEM_DEFAULT, AppTheme.fromString("unknown"))

        val vm = TimerViewModel(
            savedStateHandle = SavedStateHandle(),
            elapsedRealtimeMs = { 0L },
            initialThresholds = TimerThresholds(2, 3)
        )
        assertEquals(120, vm.uiState.value.thresholds.greenSeconds)
        assertEquals(180, vm.uiState.value.thresholds.redSeconds)
        vm.reset()
    }
}
