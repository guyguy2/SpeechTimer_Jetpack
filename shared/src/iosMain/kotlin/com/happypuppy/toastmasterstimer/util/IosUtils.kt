package com.happypuppy.toastmasterstimer.util

import platform.posix.CLOCK_MONOTONIC_RAW
import platform.posix.clock_gettime_nsec_np

actual fun defaultElapsedRealtimeMs(): Long =
    (clock_gettime_nsec_np(CLOCK_MONOTONIC_RAW.toUInt()) / 1_000_000uL).toLong()
