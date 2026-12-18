package com.happypuppy.toastmasterstimer.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Instant

class DateConvertersTest {

    private val converters = DateConverters()

    @Test
    fun roundTrip_epochZero() {
        val instant = converters.fromTimestamp(0L)
        assertEquals(Instant.fromEpochMilliseconds(0L), instant)
        assertEquals(0L, converters.dateToTimestamp(instant))
    }

    @Test
    fun roundTrip_positiveTimestamp() {
        val timestamp = 1_763_848_608_123L
        val instant = converters.fromTimestamp(timestamp)
        assertEquals(Instant.fromEpochMilliseconds(timestamp), instant)
        assertEquals(timestamp, converters.dateToTimestamp(instant))
    }

    @Test
    fun nullValues_returnNullInBothDirections() {
        assertNull(converters.fromTimestamp(null))
        assertNull(converters.dateToTimestamp(null))
    }
}
