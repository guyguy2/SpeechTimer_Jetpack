package com.happypuppy.toastmasterstimer.ui.screens

import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class MainTopBarAutoSizeTest {

    @Test
    fun minFontSize_preserves14SpAtNormalAndSmallFontScales() {
        assertEquals(14.sp, scaledMainTopBarMinFontSize(fontScale = 1.0f, maxFontSize = 22.sp))
        assertEquals(14.sp, scaledMainTopBarMinFontSize(fontScale = 0.85f, maxFontSize = 22.sp))
    }

    @Test
    fun minFontSize_scalesDownProportionallyAt2xFontScale() {
        val scaled = scaledMainTopBarMinFontSize(fontScale = 2.0f, maxFontSize = 22.sp)
        assertEquals(7f, scaled.value, 0.001f)
        // Visual size = 7.sp * 2.0 = 14.dp
        assertEquals(14f, scaled.value * 2.0f, 0.001f)
    }

    @Test
    fun minFontSize_neverExceedsMaxFontSize() {
        assertEquals(12.sp, scaledMainTopBarMinFontSize(fontScale = 1.0f, maxFontSize = 12.sp))
    }

    @Test
    fun stepSize_scalesSmoothlyAndClampsMinimum() {
        assertEquals(1f, scaledMainTopBarStepSize(fontScale = 1.0f).value, 0.001f)
        assertEquals(0.5f, scaledMainTopBarStepSize(fontScale = 2.0f).value, 0.001f)
        assertEquals(0.25f, scaledMainTopBarStepSize(fontScale = 10.0f).value, 0.001f)
    }
}
