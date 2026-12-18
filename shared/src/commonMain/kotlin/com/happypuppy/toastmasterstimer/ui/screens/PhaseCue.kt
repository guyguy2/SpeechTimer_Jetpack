package com.happypuppy.toastmasterstimer.ui.screens

import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.phase_label_before_green
import com.happypuppy.toastmasterstimer.resources.phase_label_green
import com.happypuppy.toastmasterstimer.resources.phase_label_red
import com.happypuppy.toastmasterstimer.resources.phase_label_yellow
import com.happypuppy.toastmasterstimer.resources.phase_spoken_before_green
import com.happypuppy.toastmasterstimer.resources.phase_spoken_green
import com.happypuppy.toastmasterstimer.resources.phase_spoken_red
import com.happypuppy.toastmasterstimer.resources.phase_spoken_yellow
import com.happypuppy.toastmasterstimer.util.TimerPhase
import org.jetbrains.compose.resources.StringResource

/** Which icon a phase shows next to its label. Each key is a different shape, not only a different color. */
enum class PhaseIcon { HOURGLASS, CHECK, WARNING, STOP }

/** What the timer shows and says for one phase, as resource handles so the mapping stays unit-testable. */
data class PhaseCue(
    val labelRes: StringResource,
    val spokenRes: StringResource,
    val icon: PhaseIcon
)

fun phaseCue(phase: TimerPhase): PhaseCue = when (phase) {
    TimerPhase.BEFORE_GREEN ->
        PhaseCue(Res.string.phase_label_before_green, Res.string.phase_spoken_before_green, PhaseIcon.HOURGLASS)
    TimerPhase.GREEN ->
        PhaseCue(Res.string.phase_label_green, Res.string.phase_spoken_green, PhaseIcon.CHECK)
    TimerPhase.YELLOW ->
        PhaseCue(Res.string.phase_label_yellow, Res.string.phase_spoken_yellow, PhaseIcon.WARNING)
    TimerPhase.RED ->
        PhaseCue(Res.string.phase_label_red, Res.string.phase_spoken_red, PhaseIcon.STOP)
}

/**
 * Spoken form of an elapsed time such as "1 minute 4 seconds". Zero parts are left out ("1 minute"),
 * except that 0 seconds is spoken as "0 seconds". [minutesText] and [secondsText] supply the
 * localized, pluralized parts so this stays pure.
 */
fun spokenDuration(
    totalSeconds: Int,
    minutesText: (Int) -> String,
    secondsText: (Int) -> String
): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return buildList {
        if (minutes > 0) add(minutesText(minutes))
        if (seconds > 0 || minutes == 0) add(secondsText(seconds))
    }.joinToString(" ")
}
