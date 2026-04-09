package com.example.myapplication1.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerUtilsTest {

    @Test
    fun calculateRemainingMillis_returnsZero_whenExpired() {
        val remaining = TimerUtils.calculateRemainingMillis(endTimestampMillis = 1_000L, nowMillis = 2_500L)

        assertEquals(0L, remaining)
    }

    @Test
    fun formatRemainingTime_roundsUpToNextSecond() {
        val formatted = TimerUtils.formatRemainingTime(remainingMillis = 61_200L)

        assertEquals("01:02", formatted)
    }

    @Test
    fun calculateEndTimestamp_addsMinutesToCurrentTime() {
        val endTimestamp = TimerUtils.calculateEndTimestamp(durationMinutes = 5, nowMillis = 10_000L)

        assertEquals(310_000L, endTimestamp)
    }
}
