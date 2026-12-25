package com.happypuppy.toastmasterstimer

import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.toastmasterstimer.util.defaultElapsedRealtimeMs
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/**
 * Verifies the KMP default clock delegates to Android's boot-relative [SystemClock.elapsedRealtime]
 * so running timers survive process death and keep advancing during Doze / deep sleep.
 */
@RunWith(AndroidJUnit4::class)
class AndroidClockInstrumentedTest {

    @Test
    fun defaultElapsedRealtimeMs_matchesSystemClockElapsedRealtime() {
        val before = SystemClock.elapsedRealtime()
        val actual = defaultElapsedRealtimeMs()
        val after = SystemClock.elapsedRealtime()

        val deltaMs = when {
            actual < before -> before - actual
            actual > after -> actual - after
            else -> 0L
        }
        assertTrue(
            "Expected defaultElapsedRealtimeMs ($actual) to match SystemClock.elapsedRealtime ($before..$after), delta=${deltaMs}ms",
            abs(actual - before) <= 50L || deltaMs <= 50L
        )
    }
}
