package com.happypuppy.toastmasterstimer.model

import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.preset_title_evaluation
import com.happypuppy.toastmasterstimer.resources.preset_title_ice_breaker
import com.happypuppy.toastmasterstimer.resources.preset_title_speech
import com.happypuppy.toastmasterstimer.resources.preset_title_table_topics
import com.happypuppy.toastmasterstimer.resources.speech_type_custom
import com.happypuppy.toastmasterstimer.resources.speech_type_evaluation
import com.happypuppy.toastmasterstimer.resources.speech_type_ice_breaker
import com.happypuppy.toastmasterstimer.resources.speech_type_speech
import com.happypuppy.toastmasterstimer.resources.speech_type_table_topics
import org.jetbrains.compose.resources.StringResource

/**
 * The kinds of speech the timer can run, and the single source of truth for their preset ranges.
 *
 * [id] is persisted-grade: routes carry it and Wave 4 maps stored title strings to it, so an id
 * must never change or be reused. [label] is the stable English string saved in Room; [labelRes]
 * provides the localized display name for the UI. Presets have a fixed range; [CUSTOM] takes its
 * range from the caller, so its preset range is null.
 */
enum class SpeechType(
    val id: String,
    val label: String,
    val labelRes: StringResource,
    val cardTitleRes: StringResource,
    val presetMinMinutes: Int?,
    val presetMaxMinutes: Int?
) {
    TABLE_TOPICS(
        "table_topics",
        "TABLE TOPICS",
        Res.string.speech_type_table_topics,
        Res.string.preset_title_table_topics,
        1,
        2
    ),
    EVALUATION(
        "evaluation",
        "EVALUATION",
        Res.string.speech_type_evaluation,
        Res.string.preset_title_evaluation,
        2,
        3
    ),
    ICE_BREAKER(
        "ice_breaker",
        "ICE BREAKER",
        Res.string.speech_type_ice_breaker,
        Res.string.preset_title_ice_breaker,
        4,
        6
    ),
    SPEECH(
        "speech",
        "SPEECH",
        Res.string.speech_type_speech,
        Res.string.preset_title_speech,
        5,
        7
    ),
    CUSTOM(
        "custom",
        "Custom Speech",
        Res.string.speech_type_custom,
        Res.string.speech_type_custom,
        null,
        null
    );

    /**
     * The title shown on the timer screen: "TABLE TOPICS (1 TO 2 MIN)" for presets and
     * "Custom Speech (3 - 8 min)" for a custom range. [customLabel] only renames a custom speech.
     */
    fun timerTitle(minMinutes: Int, maxMinutes: Int, customLabel: String? = null): String =
        if (this == CUSTOM) {
            val name = customLabel?.takeIf { it.isNotBlank() } ?: label
            "$name ($minMinutes - $maxMinutes min)"
        } else {
            "$label ($minMinutes TO $maxMinutes MIN)"
        }

    companion object {
        /** The fixed-range types in the order the Main screen lists them. */
        val presets: List<SpeechType> = entries.filter { it != CUSTOM }

        fun fromId(id: String): SpeechType? = entries.firstOrNull { it.id == id }
    }
}
