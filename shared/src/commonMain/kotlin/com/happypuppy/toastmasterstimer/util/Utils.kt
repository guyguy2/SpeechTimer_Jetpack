package com.happypuppy.toastmasterstimer.util

/** Boot-relative monotonic elapsed milliseconds, safe across process death and deep sleep. */
expect fun defaultElapsedRealtimeMs(): Long

/** Formats non-negative elapsed seconds as zero-padded `"MM:SS"`. */
fun formatTime(seconds: Int): String {
    val safeSeconds = seconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val remainingSeconds = safeSeconds % 60
    return "${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}"
}
