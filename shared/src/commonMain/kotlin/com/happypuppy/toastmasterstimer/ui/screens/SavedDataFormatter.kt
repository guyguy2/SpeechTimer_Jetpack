package com.happypuppy.toastmasterstimer.ui.screens

import com.happypuppy.toastmasterstimer.data.database.repository.Speaker
import com.happypuppy.toastmasterstimer.model.SpeechType
import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.share_field_duration
import com.happypuppy.toastmasterstimer.resources.share_field_name
import com.happypuppy.toastmasterstimer.resources.share_field_phase
import com.happypuppy.toastmasterstimer.resources.share_field_recorded_on
import com.happypuppy.toastmasterstimer.resources.share_field_speech_type
import com.happypuppy.toastmasterstimer.resources.share_field_target_range
import com.happypuppy.toastmasterstimer.resources.share_footer_all
import com.happypuppy.toastmasterstimer.resources.share_footer_single
import com.happypuppy.toastmasterstimer.resources.share_header
import com.happypuppy.toastmasterstimer.util.TimerPhase
import com.happypuppy.toastmasterstimer.util.formatTime
import org.jetbrains.compose.resources.getString
import kotlin.time.Instant

/** Localized templates and labels used when formatting saved speeches for sharing. */
data class SpeakerShareLabels(
    val header: String,
    val footerSingle: String,
    val footerAll: String,
    val nameFormat: String,
    val speechTypeFormat: String,
    val targetRangeFormat: String,
    val durationFormat: String,
    val phaseFormat: String,
    val recordedOnFormat: String,
    val phaseLabels: Map<TimerPhase, String> = emptyMap(),
    val speechTypeLabels: Map<String, String> = emptyMap()
) {
    companion object {
        suspend fun resolve(useAndroidFooter: Boolean = false): SpeakerShareLabels {
            val singleFooter = getString(Res.string.share_footer_single)
            val allFooter = if (useAndroidFooter) getString(Res.string.share_footer_all) else singleFooter
            return SpeakerShareLabels(
                header = getString(Res.string.share_header),
                footerSingle = singleFooter,
                footerAll = allFooter,
                nameFormat = getString(Res.string.share_field_name),
                speechTypeFormat = getString(Res.string.share_field_speech_type),
                targetRangeFormat = getString(Res.string.share_field_target_range),
                durationFormat = getString(Res.string.share_field_duration),
                phaseFormat = getString(Res.string.share_field_phase),
                recordedOnFormat = getString(Res.string.share_field_recorded_on),
                phaseLabels = TimerPhase.entries.associateWith { phase ->
                    getString(phaseCue(phase).labelRes)
                },
                speechTypeLabels = SpeechType.entries.associate { it.id to getString(it.labelRes) }
            )
        }
    }
}

private fun formatSingleStringArg(template: String, value: String): String =
    when {
        template.contains("%1\$s") -> template.replace("%1\$s", value)
        template.contains("%s") -> template.replaceFirst("%s", value)
        else -> template
    }

/**
 * Formats a target range `[minSeconds]..[maxSeconds]` as `"1–2"` when both bounds are positive
 * whole minutes, `"MM:SS–MM:SS"` when either bound has sub-minute precision, or `null` when either
 * bound is missing or invalid.
 */
fun formatTargetRangeMinutes(minSeconds: Int?, maxSeconds: Int?): String? {
    if (minSeconds == null || maxSeconds == null) return null
    if (minSeconds <= 0 || maxSeconds < minSeconds) return null
    return if (minSeconds % 60 == 0 && maxSeconds % 60 == 0) {
        "${minSeconds / 60}\u2013${maxSeconds / 60}"
    } else {
        "${formatTime(minSeconds)}\u2013${formatTime(maxSeconds)}"
    }
}

/** Parses a persisted [TimerPhase] name tolerantly, returning `null` for unknown or blank input. */
fun parseTimerPhase(raw: String?): TimerPhase? {
    val normalized = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return TimerPhase.entries.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
}

/** Formats one [Speaker] summary block, omitting target range and phase for legacy v2 rows. */
fun formatSpeakerSummary(
    speaker: Speaker,
    formattedDate: String,
    labels: SpeakerShareLabels,
    phaseLabel: String? = null
): String {
    val targetRange = formatTargetRangeMinutes(speaker.minSeconds, speaker.maxSeconds)
    val resolvedPhaseLabel = phaseLabel?.takeIf { it.isNotBlank() }
        ?: parseTimerPhase(speaker.phaseReached)?.let { labels.phaseLabels[it] }
    val displaySpeechType = labels.speechTypeLabels[speaker.speechTypeId] ?: speaker.speechType

    return buildList {
        add(formatSingleStringArg(labels.nameFormat, speaker.name))
        add(formatSingleStringArg(labels.speechTypeFormat, displaySpeechType))
        if (targetRange != null) {
            add(formatSingleStringArg(labels.targetRangeFormat, targetRange))
        }
        add(formatSingleStringArg(labels.durationFormat, speaker.duration))
        if (resolvedPhaseLabel != null) {
            add(formatSingleStringArg(labels.phaseFormat, resolvedPhaseLabel))
        }
        add(formatSingleStringArg(labels.recordedOnFormat, formattedDate))
    }.joinToString("\n")
}

fun formatSingleSpeakerShareText(
    speaker: Speaker,
    formattedDate: String,
    labels: SpeakerShareLabels,
    phaseLabel: String? = null
): String = buildString {
    appendLine(labels.header)
    appendLine()
    appendLine(formatSpeakerSummary(speaker, formattedDate, labels, phaseLabel))
    appendLine()
    append(labels.footerSingle)
}

fun formatAllSpeakersShareText(
    speakers: List<Speaker>,
    formatDate: (Instant) -> String,
    labels: SpeakerShareLabels
): String {
    if (speakers.isEmpty()) return ""
    return speakers.joinToString(
        prefix = "${labels.header}\n\n",
        separator = "\n--------------------------\n",
        postfix = "\n\n${labels.footerAll}"
    ) { speaker ->
        formatSpeakerSummary(speaker, formatDate(speaker.createdAt), labels)
    }
}
