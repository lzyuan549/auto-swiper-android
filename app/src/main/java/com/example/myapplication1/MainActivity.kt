package com.example.myapplication1

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication1.data.SettingsManager
import com.example.myapplication1.service.AutoSwipeAccessibilityService
import com.example.myapplication1.ui.theme.MyApplication1Theme
import com.example.myapplication1.utils.SwipeManager
import com.example.myapplication1.utils.TimerUtils
import com.example.myapplication1.utils.ValidationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private val closeAppReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != AutoSwipeAccessibilityService.ACTION_REQUEST_CLOSE_APP) {
                return
            }

            Log.d(TAG, "Received auto-exit broadcast")
            finishAndRemoveTask()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Log.d(TAG, "Notification permission granted: $isGranted")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate started")

        try {
            ContextCompat.registerReceiver(
                this,
                closeAppReceiver,
                IntentFilter(AutoSwipeAccessibilityService.ACTION_REQUEST_CLOSE_APP),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )

            enableEdgeToEdge()

            // Request notification permission for Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            setContent {
                MyApplication1Theme {
                    AutoSwipeScreen()
                }
            }
            Log.d(TAG, "onCreate completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate: ${e.message}", e)
            throw e
        }
    }

    override fun onDestroy() {
        runCatching {
            unregisterReceiver(closeAppReceiver)
        }
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoSwipeScreen() {
    val context = LocalContext.current
    val TAG = "AutoSwipeScreen"

    Log.d(TAG, "AutoSwipeScreen composing")

    val settingsManager = remember {
        try {
            SettingsManager(context)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating SettingsManager: ${e.message}", e)
            null
        }
    }

    val swipeManager = remember {
        try {
            SwipeManager(context.resources.displayMetrics, context)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating SwipeManager: ${e.message}", e)
            null
        }
    }

    if (settingsManager == null || swipeManager == null) {
        ErrorScreen()
        return
    }

    // Observe settings with safe defaults
    val minInterval by settingsManager.minInterval.collectAsStateWithLifecycle(
        initialValue = SettingsManager.DEFAULT_MIN_INTERVAL
    )
    val maxInterval by settingsManager.maxInterval.collectAsStateWithLifecycle(
        initialValue = SettingsManager.DEFAULT_MAX_INTERVAL
    )
    val swipeCount by settingsManager.swipeCount.collectAsStateWithLifecycle(initialValue = 0L)
    val timerEnabled by settingsManager.timerEnabled.collectAsStateWithLifecycle(initialValue = false)
    val timerDurationMinutes by settingsManager.timerDurationMinutes.collectAsStateWithLifecycle(
        initialValue = TimerUtils.DEFAULT_TIMER_DURATION_MINUTES
    )
    val timerActive by settingsManager.timerActive.collectAsStateWithLifecycle(initialValue = false)
    val timerEndTimestamp by settingsManager.timerEndTimestamp.collectAsStateWithLifecycle(initialValue = 0L)

    // Local state
    var minIntervalInput by remember { mutableStateOf(SettingsManager.DEFAULT_MIN_INTERVAL.toString()) }
    var maxIntervalInput by remember { mutableStateOf(SettingsManager.DEFAULT_MAX_INTERVAL.toString()) }
    var timerEnabledInput by remember { mutableStateOf(false) }
    var timerDurationInput by remember { mutableStateOf(TimerUtils.DEFAULT_TIMER_DURATION_MINUTES.toString()) }
    var isServiceEnabled by remember { mutableStateOf(false) }
    var isSwipeActive by remember { mutableStateOf(false) }
    var remainingTimeText by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf("") }
    var validationIsError by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Update input fields when settings change
    LaunchedEffect(minInterval) {
        minIntervalInput = minInterval.toString()
    }
    LaunchedEffect(maxInterval) {
        maxIntervalInput = maxInterval.toString()
    }
    LaunchedEffect(timerEnabled) {
        timerEnabledInput = timerEnabled
    }
    LaunchedEffect(timerDurationMinutes) {
        timerDurationInput = timerDurationMinutes.toString()
    }

    LaunchedEffect(timerActive, timerEndTimestamp) {
        if (!timerActive || timerEndTimestamp <= 0L) {
            remainingTimeText = ""
            return@LaunchedEffect
        }

        while (true) {
            val remainingMillis = TimerUtils.calculateRemainingMillis(timerEndTimestamp)
            remainingTimeText = TimerUtils.formatRemainingTime(remainingMillis)

            if (remainingMillis <= 0L) {
                break
            }

            delay(1000)
        }
    }

    // Check accessibility service status periodically
    LaunchedEffect(Unit) {
        try {
            while (true) {
                isServiceEnabled = isAccessibilityServiceEnabled(context)
                isSwipeActive =
                    AutoSwipeAccessibilityService.getCurrentInstance()?.isAutoSwipeActive()
                        ?: false
                delay(1000)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in status check loop: ${e.message}", e)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Permission Status Card
            PermissionStatusCard(
                isEnabled = isServiceEnabled,
                onOpenSettings = { openAccessibilitySettings(context) }
            )

            // Interval Settings Card
            IntervalSettingsCard(
                minInterval = minIntervalInput,
                maxInterval = maxIntervalInput,
                timerEnabled = timerEnabledInput,
                timerDurationMinutes = timerDurationInput,
                onMinIntervalChange = { minIntervalInput = it },
                onMaxIntervalChange = { maxIntervalInput = it },
                onTimerEnabledChange = { timerEnabledInput = it },
                onTimerDurationChange = { timerDurationInput = it },
                onSave = {
                    val min = minIntervalInput.toIntOrNull() ?: SettingsManager.DEFAULT_MIN_INTERVAL
                    val max = maxIntervalInput.toIntOrNull() ?: SettingsManager.DEFAULT_MAX_INTERVAL
                    val resolvedTimerDuration = timerDurationInput.toIntOrNull()
                        ?: timerDurationMinutes
                    val timerValidation = if (timerEnabledInput) {
                        swipeManager.validateTimerDuration(resolvedTimerDuration)
                    } else {
                        ValidationResult.Success
                    }

                    if (timerValidation is ValidationResult.Error) {
                        validationMessage = timerValidation.message
                        validationIsError = true
                    } else {
                        when (val result = swipeManager.validateIntervalSettings(min, max)) {
                            is ValidationResult.Success -> {
                                scope.launch {
                                    settingsManager.setIntervalRange(min, max)
                                    settingsManager.setTimerConfig(timerEnabledInput, resolvedTimerDuration)
                                    validationMessage = context.getString(R.string.settings_saved_successfully)
                                    validationIsError = false
                                }
                            }
                            is ValidationResult.Warning -> {
                                validationMessage = result.message
                                validationIsError = false
                                scope.launch {
                                    settingsManager.setIntervalRange(min, max)
                                    settingsManager.setTimerConfig(timerEnabledInput, resolvedTimerDuration)
                                }
                            }
                            is ValidationResult.Error -> {
                                validationMessage = result.message
                                validationIsError = true
                            }
                        }
                    }
                }
            )

            // Validation Message
            AnimatedVisibility(visible = validationMessage.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (validationIsError)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (validationIsError) Icons.Default.Warning else Icons.Default.Check,
                            contentDescription = null,
                            tint = if (validationIsError)
                                MaterialTheme.colorScheme.onErrorContainer
                            else
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = validationMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (validationIsError)
                                MaterialTheme.colorScheme.onErrorContainer
                            else
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Service Status Card
            ServiceStatusCard(
                isServiceEnabled = isServiceEnabled,
                isSwipeActive = isSwipeActive,
                swipeCount = swipeCount,
                minInterval = minInterval,
                maxInterval = maxInterval,
                timerEnabled = timerEnabled,
                timerDurationMinutes = timerDurationMinutes,
                remainingTime = if (timerActive && isSwipeActive) remainingTimeText else null,
            )

            // Control Button
            ControlButton(
                isServiceEnabled = isServiceEnabled,
                isSwipeActive = isSwipeActive,
                onToggle = {
                    val service = AutoSwipeAccessibilityService.getCurrentInstance()
                    if (service != null) {
                        if (isSwipeActive) {
                            service.stopAutoSwipe()
                        } else {
                            service.startAutoSwipe()
                        }
                    }
                },
                onResetCount = {
                    AutoSwipeAccessibilityService.getCurrentInstance()?.resetSwipeCount()
                }
            )

            // Info Card
            InfoCard()
        }
    }
}

@Composable
fun PermissionStatusCard(isEnabled: Boolean, onOpenSettings: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isEnabled)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = stringResource(R.string.accessibility_permission),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isEnabled)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Text(
                text = if (isEnabled)
                    stringResource(R.string.service_enabled_message)
                else
                    stringResource(R.string.service_disabled_message),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isEnabled)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onErrorContainer
            )

            if (!isEnabled) {
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.open_accessibility_settings))
                }
            }
        }
    }
}

@Composable
fun IntervalSettingsCard(
    minInterval: String,
    maxInterval: String,
    timerEnabled: Boolean,
    timerDurationMinutes: String,
    onMinIntervalChange: (String) -> Unit,
    onMaxIntervalChange: (String) -> Unit,
    onTimerEnabledChange: (Boolean) -> Unit,
    onTimerDurationChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.swipe_interval_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = minInterval,
                    onValueChange = onMinIntervalChange,
                    label = { Text(stringResource(R.string.min_seconds)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = maxInterval,
                    onValueChange = onMaxIntervalChange,
                    label = { Text(stringResource(R.string.max_seconds)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.timer_exit_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.timer_exit_description),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = timerEnabled,
                    onCheckedChange = onTimerEnabledChange,
                )
            }

            AnimatedVisibility(visible = timerEnabled) {
                OutlinedTextField(
                    value = timerDurationMinutes,
                    onValueChange = onTimerDurationChange,
                    label = { Text(stringResource(R.string.timer_duration_minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = {
                        Text(stringResource(R.string.timer_duration_hint))
                    },
                )
            }

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.save_settings))
            }
        }
    }
}

@Composable
fun ServiceStatusCard(
    isServiceEnabled: Boolean,
    isSwipeActive: Boolean,
    swipeCount: Long,
    minInterval: Int,
    maxInterval: Int,
    timerEnabled: Boolean,
    timerDurationMinutes: Int,
    remainingTime: String?,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.service_status),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            StatusRow(
                label = stringResource(R.string.service_status),
                value = if (isServiceEnabled) stringResource(R.string.status_enabled) else stringResource(R.string.status_disabled),
                icon = if (isServiceEnabled) Icons.Default.CheckCircle else Icons.Default.Cancel
            )

            StatusRow(
                label = stringResource(R.string.auto_swipe),
                value = if (isSwipeActive) stringResource(R.string.status_active) else stringResource(R.string.status_stopped),
                icon = if (isSwipeActive) Icons.Default.PlayArrow else Icons.Default.Stop
            )

            StatusRow(
                label = stringResource(R.string.swipes_performed),
                value = swipeCount.toString(),
                icon = Icons.Default.Analytics
            )

            StatusRow(
                label = stringResource(R.string.interval_range),
                value = "$minInterval - $maxInterval ${stringResource(R.string.seconds)}",
                icon = Icons.Default.Timer
            )

            StatusRow(
                label = stringResource(R.string.timer_exit_title),
                value = if (timerEnabled) stringResource(R.string.status_enabled) else stringResource(R.string.status_disabled),
                icon = Icons.Default.Timer
            )

            if (timerEnabled) {
                StatusRow(
                    label = stringResource(R.string.timer_duration_minutes),
                    value = "$timerDurationMinutes ${stringResource(R.string.minutes)}",
                    icon = Icons.Default.Timer
                )
            }

            if (!remainingTime.isNullOrEmpty()) {
                StatusRow(
                    label = stringResource(R.string.remaining_time),
                    value = remainingTime,
                    icon = Icons.Default.Timer
                )
            }
        }
    }
}

@Composable
fun StatusRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ControlButton(
    isServiceEnabled: Boolean,
    isSwipeActive: Boolean,
    onToggle: () -> Unit,
    onResetCount: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = isServiceEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSwipeActive)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = if (isSwipeActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (isSwipeActive) stringResource(R.string.stop_auto_swipe) else stringResource(R.string.start_auto_swipe),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onResetCount,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.reset_swipe_count))
        }
    }
}

@Composable
fun InfoCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.how_it_works),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Text(
                text = stringResource(R.string.how_it_works_content),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

// Utility Functions
fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val serviceName = "${context.packageName}/${AutoSwipeAccessibilityService::class.java.canonicalName}"
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    )
    return enabledServices?.contains(serviceName) == true
}

fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    context.startActivity(intent)
}

@Composable
fun ErrorScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.initialization_error),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.initialization_error_message),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
