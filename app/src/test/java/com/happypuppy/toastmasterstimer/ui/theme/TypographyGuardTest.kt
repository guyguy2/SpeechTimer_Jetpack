package com.happypuppy.toastmasterstimer.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TypographyGuardTest {

    private val displaySlots: List<Pair<String, TextStyle>> = listOf(
        "displayLarge" to Typography.displayLarge,
        "displayMedium" to Typography.displayMedium,
        "displaySmall" to Typography.displaySmall,
        "headlineLarge" to Typography.headlineLarge,
        "headlineMedium" to Typography.headlineMedium,
        "headlineSmall" to Typography.headlineSmall,
        "titleLarge" to Typography.titleLarge,
    )

    private val bodyAndLabelSlots: List<Pair<String, TextStyle>> = listOf(
        "titleMedium" to Typography.titleMedium,
        "titleSmall" to Typography.titleSmall,
        "bodyLarge" to Typography.bodyLarge,
        "bodyMedium" to Typography.bodyMedium,
        "bodySmall" to Typography.bodySmall,
        "labelLarge" to Typography.labelLarge,
        "labelMedium" to Typography.labelMedium,
        "labelSmall" to Typography.labelSmall,
    )

    @Test
    fun all15Slots_useInterFontFamily() {
        (displaySlots + bodyAndLabelSlots).forEach { (name, style) ->
            assertEquals("$name should use InterFontFamily", InterFontFamily, style.fontFamily)
            assertNotEquals("$name must not fall back to FontFamily.Default", FontFamily.Default, style.fontFamily)
        }
    }

    @Test
    fun all15Slots_doNotHardcodeColor() {
        (displaySlots + bodyAndLabelSlots).forEach { (name, style) ->
            assertEquals(
                "$name must leave color as Color.Unspecified so LocalContentColor works",
                Color.Unspecified,
                style.color,
            )
        }
    }

    @Test
    fun all15Slots_defineSafeLineHeightAndDarkModeReadableWeights() {
        displaySlots.forEach { (name, style) ->
            assertTrue("$name must define explicit sp lineHeight", style.lineHeight.isSp)
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.12x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.12f,
            )
        }
        bodyAndLabelSlots.forEach { (name, style) ->
            assertTrue("$name must define explicit sp lineHeight", style.lineHeight.isSp)
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.20x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.20f,
            )
            val weight = style.fontWeight?.weight ?: FontWeight.Normal.weight
            assertTrue("$name weight ($weight) must be >= 400 for dark-mode legibility", weight >= 400)
        }
    }

    @Test
    fun numericHelpers_applyExpectedOpenTypeFeatures() {
        assertEquals("tnum", Typography.displayLarge.tabular().fontFeatureSettings)
        assertEquals("tnum, cv05, zero", Typography.titleMedium.disambiguated().fontFeatureSettings)
    }
}
