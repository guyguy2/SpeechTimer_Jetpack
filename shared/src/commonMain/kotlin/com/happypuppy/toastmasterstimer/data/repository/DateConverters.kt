package com.happypuppy.toastmasterstimer.data.repository

import androidx.room.TypeConverter
import kotlin.time.Instant

/**
 * Type converters allowing Room to store [Instant] timestamps as epoch milliseconds identically
 * across Android and iOS without changing the v3 Room schema wire format (`INTEGER`).
 */
class DateConverters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Instant? {
        return value?.let { Instant.fromEpochMilliseconds(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Instant?): Long? {
        return date?.toEpochMilliseconds()
    }
}
