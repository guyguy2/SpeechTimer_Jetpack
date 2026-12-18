package com.happypuppy.toastmasterstimer.ui.components

import androidx.compose.runtime.Composable
import com.happypuppy.toastmasterstimer.data.database.repository.Speaker
import com.happypuppy.toastmasterstimer.model.SpeechType
import com.happypuppy.toastmasterstimer.navigation.TimerRoute
import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.timer_title_custom
import com.happypuppy.toastmasterstimer.resources.timer_title_preset
import org.jetbrains.compose.resources.stringResource

/**
 * Localized title shown in UI buttons and the timer top bar for a [SpeechType] and range.
 */
@Composable
fun SpeechType.displayTitle(minMinutes: Int, maxMinutes: Int, customLabel: String? = null): String =
    if (this == SpeechType.CUSTOM) {
        val name = customLabel?.takeIf { it.isNotBlank() } ?: stringResource(labelRes)
        stringResource(Res.string.timer_title_custom, name, minMinutes, maxMinutes)
    } else {
        stringResource(Res.string.timer_title_preset, stringResource(labelRes), minMinutes, maxMinutes)
    }

/** Localized title for [TimerRoute] shown in the timer top bar. */
@Composable
fun TimerRoute.displayTitle(): String = speechType.displayTitle(minMinutes, maxMinutes, customLabel)

/**
 * Localized display name for a saved [Speaker]'s speech type, resolved via [Speaker.speechTypeId]
 * and falling back to the stored [Speaker.speechType] string for legacy or unknown entries.
 */
@Composable
fun speakerSpeechTypeDisplayName(speaker: Speaker): String =
    SpeechType.fromId(speaker.speechTypeId)?.let { stringResource(it.labelRes) } ?: speaker.speechType
