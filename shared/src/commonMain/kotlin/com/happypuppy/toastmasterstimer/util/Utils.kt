package com.happypuppy.toastmasterstimer.util

import kotlin.time.TimeSource

private val monotonicOrigin = TimeSource.Monotonic.markNow()

/** Monotonic elapsed milliseconds since app process start, safe across Android and iOS. */
fun defaultElapsedRealtimeMs(): Long = monotonicOrigin.elapsedNow().inWholeMilliseconds

/** Formats non-negative elapsed seconds as zero-padded `"MM:SS"`. */
fun formatTime(seconds: Int): String {
    val safeSeconds = seconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val remainingSeconds = safeSeconds % 60
    return "${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}"
}
