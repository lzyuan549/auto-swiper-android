package com.example.myapplication1.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.myapplication1.data.SettingsManager
import com.example.myapplication1.MainActivity
import com.example.myapplication1.R
import com.example.myapplication1.utils.SwipeManager
import com.example.myapplication1.utils.TimerUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class AutoSwipeAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "AutoSwipeService"
        const val ACTION_REQUEST_CLOSE_APP = "com.example.myapplication1.action.REQUEST_CLOSE_APP"
        private var instance: AutoSwipeAccessibilityService? = null

        fun isServiceRunning(): Boolean = instance != null

        fun getCurrentInstance(): AutoSwipeAccessibilityService? = instance
    }

    private lateinit var settingsManager: SettingsManager
    private lateinit var swipeManager: SwipeManager
    private val handler = Handler(Looper.getMainLooper())
    private var swipeRunnable: Runnable? = null
    private var exitRunnable: Runnable? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var isSwipeScheduled = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d(TAG, "Accessibility Service Connected")

        // Initialize managers
        settingsManager = SettingsManager(applicationContext)
        swipeManager = SwipeManager(resources.displayMetrics, applicationContext)

        // Start foreground service to keep this service alive
        startForegroundServiceCompat()

        // Small delay to ensure service is ready
        handler.postDelayed({
            // Check if service should auto-start based on saved state
            serviceScope.launch {
                if (settingsManager.timerActive.first()) {
                    settingsManager.clearTimerState()
                    settingsManager.setServiceRunning(false)
                }

                val isRunning = settingsManager.isServiceRunning.first()
                if (isRunning) {
                    startAutoSwipe()
                }
            }
        }, 500)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // We don't need to handle accessibility events for this use case
        // The service is only used for performing gestures
    }

    override fun onInterrupt() {
        Log.d(TAG, "Accessibility Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Accessibility Service Destroyed")
        cancelAutoExit()
        stopAutoSwipe()
        instance = null

        // Stop foreground service
        stopForegroundServiceCompat()
    }

    /**
     * Start the automatic swipe process
     */
    fun startAutoSwipe() {
        if (isSwipeScheduled) {
            Log.d(TAG, "Auto swipe already running")
            return
        }

        isSwipeScheduled = true
        Log.d(TAG, "Starting auto swipe")

        serviceScope.launch {
            settingsManager.setServiceRunning(true)
        }

        scheduleAutoExitIfNeeded()
        scheduleNextSwipe()
    }

    /**
     * Stop the automatic swipe process
     */
    fun stopAutoSwipe() {
        isSwipeScheduled = false
        swipeRunnable?.let { handler.removeCallbacks(it) }
        swipeRunnable = null
        cancelAutoExit()
        Log.d(TAG, "Stopped auto swipe")

        serviceScope.launch {
            settingsManager.setServiceRunning(false)
            settingsManager.clearTimerState()
        }
    }

    /**
     * Check if auto swipe is currently active
     */
    fun isAutoSwipeActive(): Boolean = isSwipeScheduled

    /**
     * Schedule the next swipe with random delay
     */
    private fun scheduleNextSwipe() {
        if (!isSwipeScheduled) return

        swipeRunnable = Runnable {
            performSwipe()
            if (isSwipeScheduled) {
                scheduleNextSwipe()
            }
        }

        // Get random delay based on settings
        serviceScope.launch {
            val minInterval = settingsManager.minInterval.first()
            val maxInterval = settingsManager.maxInterval.first()
            val delay = swipeManager.generateRandomInterval(minInterval, maxInterval)

            Log.d(TAG, "Next swipe scheduled in ${delay}ms")
            swipeRunnable?.let { handler.postDelayed(it, delay) }
        }
    }

    /**
     * Perform a single swipe gesture
     */
    private fun performSwipe() {
        try {
            val gesture = swipeManager.generateRandomSwipeGesture()

            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    super.onCompleted(gestureDescription)
                    Log.d(TAG, "Swipe gesture completed successfully")

                    // Increment swipe count
                    serviceScope.launch {
                        settingsManager.incrementSwipeCount()
                    }
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    super.onCancelled(gestureDescription)
                    Log.w(TAG, "Swipe gesture was cancelled")
                }
            }, null)

        } catch (e: Exception) {
            Log.e(TAG, "Error performing swipe: ${e.message}", e)
        }
    }

    private fun scheduleAutoExitIfNeeded() {
        serviceScope.launch {
            val timerEnabled = settingsManager.isTimerEnabled()

            if (!timerEnabled) {
                settingsManager.clearTimerState()
                return@launch
            }

            cancelAutoExit()

            val durationMinutes = settingsManager.getTimerDurationMinutes()
            val endTimestamp = TimerUtils.calculateEndTimestamp(durationMinutes)
            val remainingMillis = TimerUtils.calculateRemainingMillis(endTimestamp)

            settingsManager.startTimer(endTimestamp)
            exitRunnable = Runnable {
                handleTimerExpired()
            }

            Log.d(TAG, "Auto exit scheduled in ${remainingMillis}ms")
            exitRunnable?.let { handler.postDelayed(it, remainingMillis) }
        }
    }

    private fun cancelAutoExit() {
        exitRunnable?.let { handler.removeCallbacks(it) }
        exitRunnable = null
    }

    private fun handleTimerExpired() {
        Log.d(TAG, "Timer expired, stopping auto swipe and closing app UI")
        showTimeoutToast()
        showTimeoutNotification()
        stopAutoSwipe()
        requestCloseApp()
        stopForegroundServiceCompat()
    }

    private fun showTimeoutToast() {
        handler.post {
            Toast.makeText(
                applicationContext,
                getString(R.string.timer_timeout_message),
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    private fun showTimeoutNotification() {
        try {
            ensureNotificationChannel()

            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

            val notification = NotificationCompat.Builder(this, SwipeForegroundService.CHANNEL_ID)
                .setContentTitle(getString(R.string.timer_timeout_notification_title))
                .setContentText(getString(R.string.timer_timeout_message))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.notify(SwipeForegroundService.TIMEOUT_NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            Log.e(TAG, "Error showing timeout notification: ${e.message}", e)
        }
    }

    private fun requestCloseApp() {
        sendBroadcast(
            Intent(ACTION_REQUEST_CLOSE_APP).setPackage(packageName),
        )
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val channel = NotificationChannel(
            SwipeForegroundService.CHANNEL_ID,
            getString(R.string.foreground_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = getString(R.string.foreground_channel_description)
            setShowBadge(true)
            enableLights(false)
            enableVibration(false)
        }

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    /**
     * Start foreground service with proper API level handling
     */
    private fun startForegroundServiceCompat() {
        try {
            val intent = Intent(this, SwipeForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting foreground service: ${e.message}", e)
        }
    }

    /**
     * Stop foreground service
     */
    private fun stopForegroundServiceCompat() {
        try {
            val intent = Intent(this, SwipeForegroundService::class.java)
            stopService(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping foreground service: ${e.message}", e)
        }
    }

    /**
     * Get current swipe count (blocking call for display)
     */
    fun getSwipeCount(): Long {
        return runBlocking {
            settingsManager.swipeCount.first()
        }
    }

    /**
     * Reset swipe count
     */
    fun resetSwipeCount() {
        serviceScope.launch {
            settingsManager.resetSwipeCount()
        }
    }
}
