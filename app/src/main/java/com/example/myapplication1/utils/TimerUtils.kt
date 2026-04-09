package com.example.myapplication1.utils

import java.util.Locale

object TimerUtils {
    const val DEFAULT_TIMER_DURATION_MINUTES = 10
    const val MAX_TIMER_DURATION_MINUTES = 1440

    fun calculateEndTimestamp(
        durationMinutes: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        return nowMillis + durationMinutes * 60_000L
    }

    fun calculateRemainingMillis(
        endTimestampMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        return (endTimestampMillis - nowMillis).coerceAtLeast(0L)
    }

    fun formatRemainingTime(remainingMillis: Long): String {
        val totalSeconds = calculateRemainingSeconds(remainingMillis)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun calculateRemainingSeconds(remainingMillis: Long): Long {
        return ((remainingMillis.coerceAtLeast(0L) + 999L) / 1000L)
    }
}
