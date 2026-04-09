package com.example.myapplication1.utils

import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.util.DisplayMetrics
import com.example.myapplication1.R
import kotlin.math.abs
import kotlin.random.Random

class SwipeManager(private val displayMetrics: DisplayMetrics, private val context: Context) {

    companion object {
        // Swipe starting area constraints (percentage of screen)
        private const val START_X_MIN_PERCENT = 0.3f
        private const val START_X_MAX_PERCENT = 0.7f
        private const val START_Y_MIN_PERCENT = 0.4f
        private const val START_Y_MAX_PERCENT = 0.6f

        // Swipe distance constraints (percentage of screen height)
        private const val SWIPE_DISTANCE_MIN_PERCENT = 0.2f
        private const val SWIPE_DISTANCE_MAX_PERCENT = 0.4f

        // Swipe duration constraints (milliseconds)
        private const val SWIPE_DURATION_MIN_MS = 100L
        private const val SWIPE_DURATION_MAX_MS = 400L

        // Bezier curve control point offset range (percentage of distance)
        private const val BEZIER_OFFSET_MIN_PERCENT = 0.1f
        private const val BEZIER_OFFSET_MAX_PERCENT = 0.3f
    }

    private val screenWidth = displayMetrics.widthPixels.toFloat()
    private val screenHeight = displayMetrics.heightPixels.toFloat()

    /**
     * Generate a randomized swipe gesture that mimics natural human behavior
     * @return GestureDescription for vertical upward swipe
     */
    fun generateRandomSwipeGesture(): GestureDescription {
        // Generate random start point
        val startX = randomFloat(
            screenWidth * START_X_MIN_PERCENT,
            screenWidth * START_X_MAX_PERCENT
        )
        val startY = randomFloat(
            screenHeight * START_Y_MIN_PERCENT,
            screenHeight * START_Y_MAX_PERCENT
        )

        // Generate random swipe distance (upward, so negative Y)
        val swipeDistance = randomFloat(
            screenHeight * SWIPE_DISTANCE_MIN_PERCENT,
            screenHeight * SWIPE_DISTANCE_MAX_PERCENT
        )
        val endY = startY - swipeDistance

        // Slight horizontal variation for more natural movement
        val endX = startX + randomFloat(-50f, 50f)

        // Generate Bezier curve control points for natural path
        val controlPoint1X = startX + randomFloat(-30f, 30f)
        val controlPoint1Y = startY - (swipeDistance * 0.33f) + randomFloat(-20f, 20f)

        val controlPoint2X = endX + randomFloat(-30f, 30f)
        val controlPoint2Y = endY + (swipeDistance * 0.33f) + randomFloat(-20f, 20f)

        // Random swipe duration
        val duration = Random.nextLong(SWIPE_DURATION_MIN_MS, SWIPE_DURATION_MAX_MS + 1)

        // Create path with cubic Bezier curve
        val path = Path().apply {
            moveTo(startX, startY)
            cubicTo(
                controlPoint1X, controlPoint1Y,
                controlPoint2X, controlPoint2Y,
                endX, ensureWithinBounds(endY, 50f, screenHeight - 50f)
            )
        }

        // Build gesture description
        val strokeDescription = GestureDescription.StrokeDescription(path, 0, duration)
        return GestureDescription.Builder()
            .addStroke(strokeDescription)
            .build()
    }

    /**
     * Generate random delay interval in milliseconds based on min and max seconds
     */
    fun generateRandomInterval(minSeconds: Int, maxSeconds: Int): Long {
        // Use normal distribution for more realistic timing
        val mean = (minSeconds + maxSeconds) / 2.0
        val stdDev = (maxSeconds - minSeconds) / 4.0

        val randomValue = Random.nextGaussian() * stdDev + mean
        val clampedValue = randomValue.coerceIn(minSeconds.toDouble(), maxSeconds.toDouble())

        return (clampedValue * 1000).toLong()
    }

    /**
     * Get detailed information about the next swipe for logging/display
     */
    fun getSwipeInfo(): SwipeInfo {
        val startX = randomFloat(
            screenWidth * START_X_MIN_PERCENT,
            screenWidth * START_X_MAX_PERCENT
        )
        val startY = randomFloat(
            screenHeight * START_Y_MIN_PERCENT,
            screenHeight * START_Y_MAX_PERCENT
        )
        val distance = randomFloat(
            screenHeight * SWIPE_DISTANCE_MIN_PERCENT,
            screenHeight * SWIPE_DISTANCE_MAX_PERCENT
        )
        val duration = Random.nextLong(SWIPE_DURATION_MIN_MS, SWIPE_DURATION_MAX_MS + 1)

        return SwipeInfo(
            startX = startX.toInt(),
            startY = startY.toInt(),
            endY = (startY - distance).toInt(),
            durationMs = duration
        )
    }

    private fun randomFloat(min: Float, max: Float): Float {
        return min + Random.nextFloat() * (max - min)
    }

    private fun ensureWithinBounds(value: Float, min: Float, max: Float): Float {
        return value.coerceIn(min, max)
    }

    /**
     * Validate if the interval settings are valid
     */
    fun validateIntervalSettings(minSeconds: Int, maxSeconds: Int): ValidationResult {
        return when {
            minSeconds < 1 -> ValidationResult.Error(context.getString(R.string.validation_min_interval))
            maxSeconds < minSeconds -> ValidationResult.Error(context.getString(R.string.validation_max_greater))
            maxSeconds > 300 -> ValidationResult.Error(context.getString(R.string.validation_max_limit))
            abs(maxSeconds - minSeconds) < 2 -> ValidationResult.Warning(context.getString(R.string.validation_narrow_range))
            else -> ValidationResult.Success
        }
    }

    fun validateTimerDuration(durationMinutes: Int): ValidationResult {
        return when {
            durationMinutes < 1 -> ValidationResult.Error(context.getString(R.string.validation_timer_min_duration))
            durationMinutes > TimerUtils.MAX_TIMER_DURATION_MINUTES -> ValidationResult.Error(
                context.getString(R.string.validation_timer_max_duration)
            )
            else -> ValidationResult.Success
        }
    }
}

data class SwipeInfo(
    val startX: Int,
    val startY: Int,
    val endY: Int,
    val durationMs: Long
)

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Warning(val message: String) : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}

/**
 * Extension function to generate Gaussian-distributed random numbers
 */
private fun Random.nextGaussian(): Double {
    var v1: Double
    var v2: Double
    var s: Double
    do {
        v1 = 2 * nextDouble() - 1
        v2 = 2 * nextDouble() - 1
        s = v1 * v1 + v2 * v2
    } while (s >= 1 || s == 0.0)
    return v1 * Math.sqrt(-2 * Math.log(s) / s)
}
