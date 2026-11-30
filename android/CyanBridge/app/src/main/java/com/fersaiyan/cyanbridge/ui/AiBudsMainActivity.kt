package com.fersaiyan.cyanbridge.ui

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.SurfaceTexture
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Surface
import android.view.TextureView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.fersaiyan.cyanbridge.ai.CarModeAudioManager
import com.fersaiyan.cyanbridge.ai.GeminiConfig
import com.fersaiyan.cyanbridge.ai.GeminiGlassAssistant
import com.fersaiyan.cyanbridge.ai.IncomingCallAnnouncer
import com.fersaiyan.cyanbridge.devices.tunebuds.TuneBudsManager
import com.fersaiyan.cyanbridge.devices.tunebuds.TuneBudsProtocol
import com.fersaiyan.cyanbridge.devices.tunebuds.TuneBudsState
import com.fersaiyan.cyanbridge.media.AudioPreset
import com.fersaiyan.cyanbridge.media.ColorPreset
import com.fersaiyan.cyanbridge.media.MediaProcessingOptions
import com.fersaiyan.cyanbridge.media.MetaVideoProcessor
import com.fersaiyan.cyanbridge.media.TuneBudsWifiImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private val CardBorderColor = Color.White.copy(alpha = 0.08f)
private val AccentBlue = Color(0xFF5B9BFF)
private val AccentEmerald = Color(0xFF34D399)
private val AccentRed = Color(0xFFEF5350)

private val TUNEBUDS_COMPANY_IDS = setOf(0x475A, 0x455A, 0x535A, 0x4D5A)
private const val TUNEBUDS_SERVICE_UUID = "0000fdb3-0000-1000-8000-00805f9b34fb"

private data class BleFoundDevice(
    val bleAddress: String,
    val connectAddress: String,
    val displayName: String,
    val rssi: Int,
    val isTuneBuds: Boolean,
)

class AiBudsMainActivity : ComponentActivity() {
    private lateinit var tuneBuds: TuneBudsManager
    private lateinit var gemini: GeminiGlassAssistant

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyLockScreenPolicy(intent)

        val perms = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.RECORD_AUDIO)
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.READ_CALL_LOG)
            add(Manifest.permission.READ_CONTACTS)
        }.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }

        if (perms.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, perms.toTypedArray(), 101)
        }

        tuneBuds = TuneBudsManager.getInstance(applicationContext)
        val carMode = CarModeAudioManager.getInstance(applicationContext)
        val callAnnouncer = IncomingCallAnnouncer.getInstance(applicationContext)
        gemini = GeminiGlassAssistant.getInstance(applicationContext)
        gemini.bindToGlasses(tuneBuds)

        if (intent?.action == Intent.ACTION_VOICE_COMMAND) {
            gemini.triggerFromVoiceButton(tuneBuds)
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AccentBlue,
                    secondary = AccentEmerald,
                    background = Color(0xFF0A0D14),
                    surface = Color(0xFF131924),
                    surfaceVariant = Color(0xFF1C2433),
                    onBackground = Color(0xFFF1F5F9),
                    onSurface = Color(0xFFF1F5F9),
                    onSurfaceVariant = Color(0xFF94A3B8),
                ),
            ) {
                AiBudsRootScreen(
                    tuneBuds = tuneBuds,
                    carMode = carMode,
                    callAnnouncer = callAnnouncer,
                    gemini = gemini,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyLockScreenPolicy(intent)
        if (intent.action == Intent.ACTION_VOICE_COMMAND && ::gemini.isInitialized && ::tuneBuds.isInitialized) {
            gemini.triggerFromVoiceButton(tuneBuds)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::tuneBuds.isInitialized && tuneBuds.isConnected()) {
            tuneBuds.refreshStatus()
        }
    }

    private fun applyLockScreenPolicy(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VOICE_COMMAND && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiBudsRootScreen(
    tuneBuds: TuneBudsManager,
    carMode: CarModeAudioManager,
    callAnnouncer: IncomingCallAnnouncer,
    gemini: GeminiGlassAssistant,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val glassState by tuneBuds.state.collectAsState()
    val carModeEnabled by carMode.isCarModeEnabled.collectAsState()
    val carModeStatus by carMode.statusMessage.collectAsState()

    LaunchedEffect(glassState.protocolState) {
        if (glassState.protocolState == "CONNECTED") {
            while (isActive) {
                delay(30_000L)
                val cur = tuneBuds.state.value
                if (cur.protocolState == "CONNECTED" && !cur.isVideoRecording && !cur.isAudioRecording) {
                    tuneBuds.pollBattery()
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (selectedTab == 0) "AiBuds Studio" else "Медиатека",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { tuneBuds.refreshStatus() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Headphones, contentDescription = null) },
                    label = { Text("Устройства") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
                    label = { Text("Медиа") },
                )
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (selectedTab == 0) {
                DeviceTab(
                    state = glassState,
                    carModeEnabled = carModeEnabled,
                    carModeStatus = carModeStatus,
                    tuneBuds = tuneBuds,
                    carMode = carMode,
                    gemini = gemini,
                    onOpenAiSheet = { showSettingsSheet = true },
                )
            } else {
                MediaTab(state = glassState, tuneBuds = tuneBuds)
            }
        }
    }

    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            SettingsSheetContent(
                gemini = gemini,
                tuneBuds = tuneBuds,
                callAnnouncer = callAnnouncer,
            )
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun DeviceTab(
    state: TuneBudsState,
    carModeEnabled: Boolean,
    carModeStatus: String?,
    tuneBuds: TuneBudsManager,
    carMode: CarModeAudioManager,
    gemini: GeminiGlassAssistant,
    onOpenAiSheet: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val geminiBusy by gemini.isBusy.collectAsState()
    var showConnectDialog by remember { mutableStateOf(false) }

    val prefs = remember { context.getSharedPreferences("aibuds_ui_prefs", Context.MODE_PRIVATE) }
    var savedMac by remember { mutableStateOf(prefs.getString("last_mac", null)) }
    var savedName by remember { mutableStateOf(prefs.getString("last_name", null)) }
    val isConnected = state.protocolState == "CONNECTED"
    val activeName = state.deviceName ?: savedName

    var recordingElapsedSec by remember { mutableLongStateOf(0L) }
    LaunchedEffect(state.isVideoRecording, state.videoRecordingStartedAtMs) {
        if (!state.isVideoRecording) {
            recordingElapsedSec = 0L
            return@LaunchedEffect
        }
        val startedAt = state.videoRecordingStartedAtMs ?: System.currentTimeMillis()
        while (isActive) {
            recordingElapsedSec = ((System.currentTimeMillis() - startedAt) / 1000L).coerceAtLeast(0L)
            delay(500L)
        }
    }

    val normalizedVideoLimitSec = state.videoLimitSeconds?.let { raw ->
        if (raw in 1..15) raw * 60 else raw
    }

    val heroBrush = if (isConnected) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF16243A),
                Color(0xFF132229),
                Color(0xFF131924),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF161D2B),
                Color(0xFF131924),
            ),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero-карточка очков
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isConnected) AccentEmerald.copy(alpha = 0.30f) else CardBorderColor,
                ),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .background(heroBrush)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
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
                                text = activeName ?: state.model ?: "AI Glasses",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isConnected) AccentEmerald else Color(0xFF64748B)),
                                )
                                Text(
                                    text = state.connectionLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isConnected) AccentEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Пилюля заряда
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, CardBorderColor),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isConnected && state.isCharging) {
                                        Icons.Default.BatteryChargingFull
                                    } else {
                                        Icons.Default.BatteryStd
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (isConnected) AccentEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (isConnected) {
                                        state.batteryPercent?.let { "$it%" } ?: "--%"
                                    } else {
                                        "--%"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (isConnected) {
                            OutlinedButton(
                                onClick = { tuneBuds.disconnect() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorderColor),
                            ) {
                                Icon(Icons.Default.BluetoothConnected, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Отключить очки", maxLines = 1)
                            }
                        } else {
                            Button(
                                onClick = { showConnectDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Icon(Icons.Default.Bluetooth, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (savedMac.isNullOrBlank()) "Подключить очки" else "Подключить",
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            if (!savedMac.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { tuneBuds.connect(savedMac!!, savedName) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f)),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Text("Быстро", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }

                    if (isConnected) {
                        state.storage?.let { st ->
                            val total = (st.usedMiB + st.freeMiB).coerceAtLeast(1L)
                            val progress = st.usedMiB.toFloat() / total.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        "Память очков",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        "Свободно ${st.freeMiB} МБ из $total МБ",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    trackColor = Color.White.copy(alpha = 0.08f),
                                )
                            }
                        }

                        state.mediaCounts?.let { counts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StatPill("Фото", "${counts.images}", Modifier.weight(1f))
                                StatPill("Видео", "${counts.videos}", Modifier.weight(1f))
                                StatPill("Аудио", "${counts.audio}", Modifier.weight(1f))
                            }
                        }
                    }

                    state.lastError?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF8A80),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Кнопки камеры
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { tuneBuds.takePhoto() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Фото", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { tuneBuds.toggleVideo() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = if (state.isVideoRecording) {
                        ButtonDefaults.buttonColors(containerColor = AccentRed)
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                ) {
                    Icon(
                        if (state.isVideoRecording) Icons.Default.Stop else Icons.Default.Videocam,
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (state.isVideoRecording) {
                            "Стоп ${formatDurationSec(recordingElapsedSec)}"
                        } else {
                            "Видео"
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }

            if (state.isVideoRecording) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AccentRed.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AccentRed),
                                )
                                Text(
                                    text = "Идёт запись видео",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFFF8A80),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            val limitText = normalizedVideoLimitSec?.let {
                                " / ${formatDurationSec(it.toLong())}"
                            }.orEmpty()
                            Text(
                                text = "${formatDurationSec(recordingElapsedSec)}$limitText",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                        if (normalizedVideoLimitSec != null && normalizedVideoLimitSec > 0) {
                            LinearProgressIndicator(
                                progress = {
                                    (recordingElapsedSec.toFloat() / normalizedVideoLimitSec.toFloat())
                                        .coerceIn(0f, 1f)
                                },
                                color = AccentRed,
                                trackColor = Color.White.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                    }
                }
            }

            // Кнопка Gemini Vision
            Surface(
                onClick = {
                    if (!geminiBusy) {
                        scope.launch {
                            gemini.ask(
                                prompt = "Опиши кратко, что сейчас перед моими глазами.",
                                withGlassPhoto = true,
                                tuneBudsManager = tuneBuds,
                            )
                            onOpenAiSheet()
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = AccentBlue.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (geminiBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentBlue,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (geminiBusy) "Gemini анализирует кадр..." else "Спросить Gemini по фото с очков",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }

            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    CarModeCard(
                        enabled = carModeEnabled,
                        status = carModeStatus,
                        onToggle = { carMode.setCarMode(it, state.deviceAddress, activeName) },
                        modifier = Modifier.weight(1f),
                    )
                    WearDetectCard(
                        enabled = state.inEarDetectionEnabled == true,
                        onToggle = { tuneBuds.setWearDetection(it) },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                CarModeCard(
                    enabled = carModeEnabled,
                    status = carModeStatus,
                    onToggle = { carMode.setCarMode(it, state.deviceAddress, activeName) },
                    modifier = Modifier.fillMaxWidth(),
                )
                WearDetectCard(
                    enabled = state.inEarDetectionEnabled == true,
                    onToggle = { tuneBuds.setWearDetection(it) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Лимит записи видео
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CardBorderColor),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Лимит записи видео", fontWeight = FontWeight.SemiBold)
                    val options = listOf(60 to "1 мин", 180 to "3 мин", 540 to "9 мин", 720 to "12 мин")
                    SegmentedOptionRow(
                        items = options,
                        selectedKey = normalizedVideoLimitSec,
                        labelOf = { it.second },
                        keyOf = { it.first },
                        onSelect = { tuneBuds.setVideoLimit(it.first) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showConnectDialog) {
        ConnectGlassesDialog(
            onDismiss = { showConnectDialog = false },
            onSelectDevice = { address, name ->
                prefs.edit()
                    .putString("last_mac", address)
                    .putString("last_name", name)
                    .apply()
                savedMac = address
                savedName = name
                tuneBuds.connect(address, name)
                showConnectDialog = false
            },
        )
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun ConnectGlassesDialog(
    onDismiss: () -> Unit,
    onSelectDevice: (address: String, name: String) -> Unit,
) {
    val context = LocalContext.current
    val btManager = remember { context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager }
    val adapter = btManager?.adapter

    var tabIndex by remember { mutableIntStateOf(0) }
    var bleDevices by remember { mutableStateOf<Map<String, BleFoundDevice>>(emptyMap()) }
    var isScanning by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var scanNonce by remember { mutableIntStateOf(0) }

    val hasConnectPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
        PackageManager.PERMISSION_GRANTED
    val hasScanPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    }

    val bonded = remember(hasConnectPerm) {
        if (hasConnectPerm && adapter?.isEnabled == true) {
            runCatching { adapter.bondedDevices?.toList().orEmpty() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
    }

    // Встроенный BLE-сканер для поиска новых очков TuneBuds/AB Mate с вычислением Classic MAC
    DisposableEffect(tabIndex, scanNonce) {
        if (tabIndex != 1) {
            isScanning = false
            return@DisposableEffect onDispose {}
        }
        if (adapter == null || !adapter.isEnabled) {
            scanError = "Включи Bluetooth на телефоне"
            isScanning = false
            return@DisposableEffect onDispose {}
        }
        if (!hasScanPerm) {
            scanError = "Нет разрешения на сканирование Bluetooth"
            isScanning = false
            return@DisposableEffect onDispose {}
        }
        val scanner = adapter.bluetoothLeScanner
        if (scanner == null) {
            scanError = "BLE-сканер недоступен"
            isScanning = false
            return@DisposableEffect onDispose {}
        }

        val mainHandler = Handler(Looper.getMainLooper())
        scanError = null
        bleDevices = emptyMap()
        isScanning = true

        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val parsed = parseBleResult(result, hasConnectPerm) ?: return
                mainHandler.post {
                    val existing = bleDevices[parsed.connectAddress]
                    val merged = if (existing != null) {
                        existing.copy(
                            displayName = if (existing.displayName.startsWith("AI Glasses") && !parsed.displayName.startsWith("AI Glasses")) {
                                parsed.displayName
                            } else {
                                existing.displayName
                            },
                            rssi = parsed.rssi,
                            isTuneBuds = existing.isTuneBuds || parsed.isTuneBuds,
                        )
                    } else {
                        parsed
                    }
                    bleDevices = bleDevices + (merged.connectAddress to merged)
                }
            }

            override fun onScanFailed(errorCode: Int) {
                mainHandler.post {
                    isScanning = false
                    scanError = "Ошибка BLE-сканирования (код $errorCode)"
                }
            }
        }

        val stopRunnable = Runnable {
            runCatching { scanner.stopScan(callback) }
            isScanning = false
        }

        runCatching {
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner.startScan(null, settings, callback)
            mainHandler.postDelayed(stopRunnable, 15_000L)
        }.onFailure { err ->
            isScanning = false
            scanError = err.message ?: "Не удалось запустить BLE-поиск"
        }

        onDispose {
            mainHandler.removeCallbacks(stopRunnable)
            runCatching { scanner.stopScan(callback) }
            isScanning = false
        }
    }

    val sortedBle = remember(bleDevices) {
        bleDevices.values.sortedWith(
            compareByDescending<BleFoundDevice> { it.isTuneBuds }
                .thenByDescending { it.rssi },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Подключение очков") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SegmentedOptionRow(
                    items = listOf(0 to "Сопряжённые", 1 to "Поиск (BLE)"),
                    selectedKey = tabIndex,
                    keyOf = { it.first },
                    labelOf = { it.second },
                    onSelect = { tabIndex = it.first },
                )

                if (tabIndex == 0) {
                    if (bonded.isEmpty()) {
                        Text(
                            text = if (adapter?.isEnabled != true) {
                                "Включи Bluetooth на телефоне."
                            } else {
                                "Нет сопряжённых устройств. Перейди на вкладку «Поиск (BLE)»."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(bonded, key = { it.address }) { device ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectDevice(device.address, device.name ?: "AI Glasses")
                                        },
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(device.name ?: "Без имени", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            device.address,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                            Text(
                                text = scanError ?: if (isScanning) "Поиск очков рядом..." else "Найдено: ${sortedBle.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (scanError != null) Color(0xFFFF8A80) else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { scanNonce++ }) {
                            Text("Ещё раз")
                        }
                    }

                    if (sortedBle.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isScanning) "Убедись, что очки включены" else "Устройства не найдены",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(sortedBle, key = { it.connectAddress }) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (item.isTuneBuds) {
                                            AccentEmerald.copy(alpha = 0.12f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                    ),
                                    border = if (item.isTuneBuds) {
                                        BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.4f))
                                    } else {
                                        null
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectDevice(item.connectAddress, item.displayName)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = item.displayName,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (item.isTuneBuds) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = AccentEmerald.copy(alpha = 0.22f),
                                                    ) {
                                                        Text(
                                                            text = "Очки",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = AccentEmerald,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = item.connectAddress,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(
                                            text = "${item.rssi} dBm",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        },
    )
}

@SuppressLint("MissingPermission")
private fun parseBleResult(result: ScanResult, hasConnectPerm: Boolean): BleFoundDevice? {
    val bleAddress = result.device?.address ?: return null
    val record = result.scanRecord
    val advertisedName = record?.deviceName?.trim()?.takeIf { it.isNotEmpty() }
        ?: if (hasConnectPerm) runCatching { result.device?.name?.trim()?.takeIf { it.isNotEmpty() } }.getOrNull() else null

    var isTuneBuds = false
    var derivedClassicAddress: String? = null

    val msd = record?.manufacturerSpecificData
    if (msd != null) {
        for (i in 0 until msd.size()) {
            val companyId = msd.keyAt(i)
            if (companyId in TUNEBUDS_COMPANY_IDS) {
                isTuneBuds = true
                val data = msd.valueAt(i)
                if (data != null && data.size >= 9) {
                    derivedClassicAddress = runCatching {
                        TuneBudsProtocol.deriveClassicAddress(data)
                    }.getOrNull()
                }
                break
            }
        }
    }

    if (!isTuneBuds) {
        val hasService = record?.serviceUuids?.any {
            it.uuid.toString().equals(TUNEBUDS_SERVICE_UUID, ignoreCase = true)
        } == true
        if (hasService) isTuneBuds = true
    }

    // Отсекаем безымянный BLE-шум, но всегда показываем распознанные очки
    if (!isTuneBuds && advertisedName.isNullOrBlank()) return null

    return BleFoundDevice(
        bleAddress = bleAddress,
        connectAddress = derivedClassicAddress ?: bleAddress,
        displayName = advertisedName ?: "AI Glasses",
        rssi = result.rssi,
        isTuneBuds = isTuneBuds,
    )
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.24f),
        border = BorderStroke(1.dp, CardBorderColor),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun <T, K> SegmentedOptionRow(
    items: List<T>,
    selectedKey: K?,
    keyOf: (T) -> K,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEach { item ->
            val isSelected = selectedKey == keyOf(item)
            Surface(
                onClick = { onSelect(item) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) {
                    AccentBlue.copy(alpha = 0.22f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) AccentBlue else CardBorderColor,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = labelOf(item),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) AccentBlue else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun CarModeCard(
    enabled: Boolean,
    status: String?,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CardBorderColor),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconBadge(Icons.Default.DirectionsCar, AccentBlue)
                    Column {
                        Text("Режим Авто (A2DP)", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Музыка на магнитолу, ИИ в очки",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(checked = enabled, onCheckedChange = onToggle)
            }
            if (!status.isNullOrBlank()) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentEmerald,
                )
            }
        }
    }
}

@Composable
private fun WearDetectCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CardBorderColor),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                IconBadge(Icons.Default.Visibility, AccentEmerald)
                Column {
                    Text("Датчик снятия очков", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Автопауза при снятии",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun MediaTab(state: TuneBudsState, tuneBuds: TuneBudsManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val processor = remember { MetaVideoProcessor(context.applicationContext) }
    val importer = remember { TuneBudsWifiImporter.getInstance(context.applicationContext) }
    val importState by importer.state.collectAsState()

    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var options by remember { mutableStateOf(MediaProcessingOptions()) }
    var exportProgress by remember { mutableStateOf<Int?>(null) }
    var showFormatDialog by remember { mutableStateOf(false) }
    var showDeleteSelectedDialog by remember { mutableStateOf(false) }

    val selectionMode = selectedPaths.isNotEmpty()

    fun reloadFiles() {
        val roots = listOfNotNull(
            context.getExternalFilesDir(null),
            importer.getMediaDir(),
        ).distinctBy { it.absolutePath }

        files = roots
            .filter { it.exists() }
            .flatMap { root ->
                root.walkTopDown()
                    .filter { it.isFile && it.extension.lowercase() in setOf("jpg", "jpeg", "png", "mp4") }
                    .toList()
            }
            .distinctBy { it.absolutePath }
            .sortedByDescending { it.lastModified() }
        selectedPaths = selectedPaths.intersect(files.map { it.absolutePath }.toSet())
    }

    LaunchedEffect(Unit) { reloadFiles() }
    LaunchedEffect(importState.isRunning) {
        if (!importState.isRunning) reloadFiles()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 4 else 2

        Column(modifier = Modifier.fillMaxSize()) {
            if (selectionMode) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AccentBlue.copy(alpha = 0.16f)),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { selectedPaths = emptySet() }) {
                                Icon(Icons.Default.Close, contentDescription = "Отмена")
                            }
                            Text(
                                text = "Выбрано: ${selectedPaths.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    selectedPaths = if (selectedPaths.size == files.size) {
                                        emptySet()
                                    } else {
                                        files.map { it.absolutePath }.toSet()
                                    }
                                },
                            ) {
                                Icon(Icons.Default.DoneAll, contentDescription = "Выбрать все")
                            }
                            Button(
                                onClick = { showDeleteSelectedDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Удалить")
                            }
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardBorderColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.mediaCounts?.let {
                                        "На очках: ${it.total} (${it.images} фото, ${it.videos} видео)"
                                    } ?: "Локальные черновики: ${files.size}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = importState.error ?: importState.statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (importState.error != null) {
                                        Color(0xFFFF8A80)
                                    } else {
                                        AccentEmerald
                                    },
                                )
                            }
                            IconButton(onClick = { reloadFiles() }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Refresh, contentDescription = "Обновить список")
                            }
                        }

                        if (importState.isRunning) {
                            if (importState.totalFiles > 0) {
                                LinearProgressIndicator(
                                    progress = { (importState.currentFilePercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        importer.startImport(tuneBuds)
                                        reloadFiles()
                                    }
                                },
                                enabled = !importState.isRunning,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                if (importState.isRunning) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Download, contentDescription = null)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (importState.isRunning) "Перенос..." else "Импорт (Wi-Fi)",
                                    maxLines = 1,
                                )
                            }

                            OutlinedButton(
                                onClick = { showFormatDialog = true },
                                enabled = !importState.isRunning && state.protocolState == "CONNECTED",
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A80)),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = "Очистить память очков")
                            }
                        }
                    }
                }
            }

            if (files.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                        Text(
                            text = "Пока нет скачанных фото и видео",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(files, key = { it.absolutePath }) { file ->
                        val isSelected = file.absolutePath in selectedPaths
                        MediaGridTile(
                            file = file,
                            processor = processor,
                            selectionMode = selectionMode,
                            isSelected = isSelected,
                            onClick = {
                                if (selectionMode) {
                                    selectedPaths = if (isSelected) {
                                        selectedPaths - file.absolutePath
                                    } else {
                                        selectedPaths + file.absolutePath
                                    }
                                } else {
                                    selectedFile = file
                                }
                            },
                            onLongClick = {
                                selectedPaths = if (isSelected) {
                                    selectedPaths - file.absolutePath
                                } else {
                                    selectedPaths + file.absolutePath
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    selectedFile?.let { file ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { if (exportProgress == null) selectedFile = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            val isVideo = file.extension.equals("mp4", ignoreCase = true)
            val isExporting = exportProgress != null

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            if (exportProgress == null) {
                                file.delete()
                                selectedFile = null
                                reloadFiles()
                                Toast.makeText(context, "Файл удалён", Toast.LENGTH_SHORT).show()
                            }
                        },
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = AccentRed)
                    }
                }

                if (isVideo) {
                    InlineVideoPlayer(
                        file = file,
                        isExporting = isExporting,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    PhotoPreview(
                        file = file,
                        processor = processor,
                        preset = options.colorPreset,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 300.dp),
                    )
                }

                // Секция изображения
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, CardBorderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
                            Text("Изображение", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }

                        SegmentedOptionRow(
                            items = ColorPreset.entries,
                            selectedKey = options.colorPreset,
                            keyOf = { it },
                            labelOf = { it.label },
                            onSelect = { options = options.copy(colorPreset = it) },
                        )

                        ToggleOptionRow(
                            title = "Апскейл 2K (2048×1536)",
                            checked = options.upscale2K,
                            onCheckedChange = { options = options.copy(upscale2K = it) },
                        )

                        if (isVideo) {
                            ToggleOptionRow(
                                title = "Стабилизация видео (EIS)",
                                checked = options.stabilize,
                                onCheckedChange = { options = options.copy(stabilize = it) },
                            )
                        }
                    }
                }

                // Секция звука для видео
                if (isVideo) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, CardBorderColor),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(18.dp))
                                Text("Звук видео", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            }

                            SegmentedOptionRow(
                                items = AudioPreset.entries,
                                selectedKey = options.audioPreset,
                                keyOf = { it },
                                labelOf = { it.label },
                                onSelect = { options = options.copy(audioPreset = it) },
                            )

                            val fastHint = if (options.requiresAudioReencode && !options.requiresVideoReencode) {
                                " • Быстрый режим (видео без пережатия)"
                            } else {
                                ""
                            }
                            Text(
                                text = options.audioPreset.hint + fastHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                ToggleOptionRow(
                    title = "Удалить черновик после сохранения",
                    checked = options.deleteDraftAfterSave,
                    onCheckedChange = { options = options.copy(deleteDraftAfterSave = it) },
                )

                exportProgress?.let { prog ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { prog / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                        Text(
                            "Экспорт в Галерею: $prog%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Button(
                    onClick = {
                        scope.launch {
                            exportProgress = 0
                            if (isVideo) {
                                // Даём InlineVideoPlayer освободить MediaPlayer и аппаратный декодер до старта Transformer
                                delay(80L)
                            }
                            runCatching {
                                if (isVideo) {
                                    processor.exportVideoToGallery(file, options) { exportProgress = it }
                                } else {
                                    processor.exportPhotoToGallery(file, options)
                                }
                            }.onSuccess {
                                Toast.makeText(context, "Сохранено в Галерею!", Toast.LENGTH_SHORT).show()
                                exportProgress = null
                                selectedFile = null
                                reloadFiles()
                            }.onFailure { err ->
                                Toast.makeText(context, "Ошибка: ${err.message}", Toast.LENGTH_LONG).show()
                                exportProgress = null
                            }
                        }
                    },
                    enabled = exportProgress == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Сохранить в Галерею", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDeleteSelectedDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedDialog = false },
            title = { Text("Удалить выбранные (${selectedPaths.size})?") },
            text = { Text("Выбранные черновики будут удалены с телефона. Файлы, уже сохранённые в Галерею, не пострадают.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        var deleted = 0
                        selectedPaths.forEach { path ->
                            if (File(path).delete()) deleted++
                        }
                        selectedPaths = emptySet()
                        showDeleteSelectedDialog = false
                        reloadFiles()
                        Toast.makeText(context, "Удалено файлов: $deleted", Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Text("Удалить", color = AccentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSelectedDialog = false }) {
                    Text("Отмена")
                }
            },
        )
    }

    if (showFormatDialog) {
        AlertDialog(
            onDismissRequest = { showFormatDialog = false },
            title = { Text("Очистить память очков?") },
            text = { Text("Все фото и видео на самих очках будут безвозвратно удалены. Скачанные на телефон файлы останутся.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFormatDialog = false
                        tuneBuds.formatStorage()
                        Toast.makeText(context, "Команда очистки отправлена на очки", Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Text("Очистить", color = AccentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFormatDialog = false }) {
                    Text("Отмена")
                }
            },
        )
    }
}

@Composable
private fun ToggleOptionRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun InlineVideoPlayer(
    file: File,
    isExporting: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = context as? LifecycleOwner

    var isPlaying by remember(file.absolutePath) { mutableStateOf(false) }
    var videoRatio by remember(file.absolutePath) { mutableFloatStateOf(16f / 9f) }
    var playerRef by remember(file.absolutePath) { mutableStateOf<MediaPlayer?>(null) }
    var durationMs by remember(file.absolutePath) { mutableIntStateOf(0) }
    var positionMs by remember(file.absolutePath) { mutableIntStateOf(0) }
    var isScrubbing by remember(file.absolutePath) { mutableStateOf(false) }
    var scrubMs by remember(file.absolutePath) { mutableFloatStateOf(0f) }

    fun releasePlayer() {
        runCatching {
            playerRef?.stop()
            playerRef?.release()
        }
        playerRef = null
        isPlaying = false
    }

    fun togglePlayback() {
        if (isExporting) return
        val mp = playerRef ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                isPlaying = false
            } else {
                mp.start()
                isPlaying = true
            }
        }
    }

    LaunchedEffect(isExporting) {
        if (isExporting) {
            releasePlayer()
        }
    }

    DisposableEffect(lifecycleOwner, file.absolutePath) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                runCatching {
                    val mp = playerRef
                    if (mp != null && mp.isPlaying) {
                        mp.pause()
                        isPlaying = false
                    }
                }
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
            releasePlayer()
        }
    }

    LaunchedEffect(playerRef, isPlaying, isScrubbing, isExporting) {
        while (isActive && isPlaying && !isExporting) {
            val mp = playerRef
            if (mp != null && !isScrubbing) {
                runCatching {
                    positionMs = mp.currentPosition.coerceAtLeast(0)
                    if (durationMs <= 0) {
                        durationMs = mp.duration.coerceAtLeast(0)
                    }
                }
            }
            delay(200L)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 190.dp, max = 280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                .clickable(enabled = !isExporting) { togglePlayback() },
            contentAlignment = Alignment.Center,
        ) {
            if (isExporting) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 2.5.dp)
                    Text(
                        text = "Плеер остановлен на время экспорта",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            var activeSurface: Surface? = null
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                                    runCatching {
                                        val surface = Surface(st)
                                        activeSurface = surface
                                        val mp = MediaPlayer().apply {
                                            setDataSource(file.absolutePath)
                                            setSurface(surface)
                                            isLooping = true
                                            setOnVideoSizeChangedListener { _, vw, vh ->
                                                if (vw > 0 && vh > 0) {
                                                    videoRatio = vw.toFloat() / vh.toFloat()
                                                }
                                            }
                                            setOnPreparedListener { readyMp ->
                                                durationMs = readyMp.duration.coerceAtLeast(0)
                                                positionMs = 0
                                                readyMp.start()
                                                isPlaying = true
                                            }
                                            prepareAsync()
                                        }
                                        playerRef = mp
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = Unit

                                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                    releasePlayer()
                                    runCatching { activeSurface?.release() }
                                    activeSurface = null
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(videoRatio.coerceIn(0.6f, 2.2f)),
                )

                if (!isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Воспроизвести", tint = Color.White)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = { togglePlayback() },
                enabled = !isExporting,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Пауза" else "Плей",
                )
            }

            val maxMs = durationMs.coerceAtLeast(1).toFloat()
            val shownMs = if (isScrubbing) scrubMs else positionMs.toFloat().coerceIn(0f, maxMs)

            Slider(
                value = shownMs,
                onValueChange = { newVal ->
                    isScrubbing = true
                    scrubMs = newVal
                },
                onValueChangeFinished = {
                    val target = scrubMs.toInt().coerceIn(0, durationMs.coerceAtLeast(0))
                    runCatching { playerRef?.seekTo(target) }
                    positionMs = target
                    isScrubbing = false
                },
                valueRange = 0f..maxMs,
                enabled = durationMs > 0 && !isExporting,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "${formatDurationSec((shownMs / 1000f).toLong())} / ${formatDurationSec((durationMs / 1000).toLong())}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PhotoPreview(
    file: File,
    processor: MetaVideoProcessor,
    preset: ColorPreset,
    modifier: Modifier = Modifier,
) {
    val baseBmp by produceState<Bitmap?>(
        initialValue = null,
        key1 = file.absolutePath,
        key2 = file.lastModified(),
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@runCatching null
                val oriented = processor.applyExifOrientation(decoded, file)
                if (oriented !== decoded) decoded.recycle()
                oriented
            }.getOrNull()
        }
    }

    val gradedBmp by produceState<Bitmap?>(initialValue = null, key1 = baseBmp, key2 = preset) {
        val src = baseBmp ?: return@produceState
        value = if (preset == ColorPreset.ORIGINAL) {
            src
        } else {
            withContext(Dispatchers.Default) {
                runCatching {
                    processor.applyPhotoEffects(src, MediaProcessingOptions(colorPreset = preset))
                }.getOrDefault(src)
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        val display = gradedBmp ?: baseBmp
        if (display != null) {
            Image(
                bitmap = display.asImageBitmap(),
                contentDescription = file.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MediaGridTile(
    file: File,
    processor: MetaVideoProcessor,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val isVideo = file.extension.equals("mp4", ignoreCase = true)
    val thumb by produceState<Bitmap?>(
        initialValue = null,
        key1 = file.absolutePath,
        key2 = file.lastModified(),
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (isVideo) {
                    val mmr = MediaMetadataRetriever()
                    try {
                        mmr.setDataSource(file.absolutePath)
                        mmr.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                            ?: mmr.getFrameAtTime(0L)
                    } finally {
                        runCatching { mmr.release() }
                    }
                } else {
                    val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                    val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@runCatching null
                    val oriented = processor.applyExifOrientation(decoded, file)
                    if (oriented !== decoded) decoded.recycle()
                    oriented
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) AccentBlue else CardBorderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        thumb?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (selectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        if (isVideo) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.68f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
            ) {
                Text(
                    text = "ВИДЕО",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@SuppressLint("BatteryLife")
@Composable
private fun SettingsSheetContent(
    gemini: GeminiGlassAssistant,
    tuneBuds: TuneBudsManager,
    callAnnouncer: IncomingCallAnnouncer,
) {
    val context = LocalContext.current
    val lifecycleOwner = context as? LifecycleOwner
    val powerManager = remember { context.getSystemService(Context.POWER_SERVICE) as PowerManager }
    var isIgnoringBatteryOpt by remember {
        mutableStateOf(powerManager.isIgnoringBatteryOptimizations(context.packageName))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isIgnoringBatteryOpt = powerManager.isIgnoringBatteryOptimizations(context.packageName)
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    val cfg by gemini.config.collectAsState()
    val activeModel by gemini.activeModel.collectAsState()
    val messages by gemini.messages.collectAsState()
    val isBusy by gemini.isBusy.collectAsState()
    val announceCalls by callAnnouncer.enabled.collectAsState()
    val scope = rememberCoroutineScope()

    var apiKey by remember(cfg) { mutableStateOf(cfg.apiKey) }
    var baseUrl by remember(cfg) { mutableStateOf(cfg.baseUrl) }
    var model by remember(cfg) { mutableStateOf(cfg.model) }
    var speak by remember(cfg) { mutableStateOf(cfg.speakResponses) }
    var autoSwitch by remember(cfg) { mutableStateOf(cfg.autoSwitchModels) }
    var promptInput by remember { mutableStateOf("") }

    fun applyConfigIfChanged() {
        val candidate = GeminiConfig(
            apiKey = apiKey,
            baseUrl = baseUrl,
            model = model,
            speakResponses = speak,
            autoSwitchModels = autoSwitch,
        )
        if (candidate != cfg) {
            gemini.updateConfig(candidate)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Настройки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, CardBorderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Озвучивать имя звонящего", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Произносит имя контакта в очки при входящем вызове",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = announceCalls,
                    onCheckedChange = { callAnnouncer.setEnabled(it) },
                )
            }
        }

        // Оптимизация батареи — важна для Gemini и Bluetooth на заблокированном экране
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(
                1.dp,
                if (isIgnoringBatteryOpt) AccentEmerald.copy(alpha = 0.35f) else CardBorderColor,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Работа в фоне (заблокированный экран)", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (isIgnoringBatteryOpt) {
                                "Оптимизация батареи отключена — Gemini и связь с очками активны в фоне"
                            } else {
                                "Отключи оптимизацию батареи, чтобы Android не усыплял Gemini и Bluetooth"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (isIgnoringBatteryOpt) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AccentEmerald.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = "Готово",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                if (!isIgnoringBatteryOpt) {
                    OutlinedButton(
                        onClick = {
                            val reqIntent = Intent(
                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:${context.packageName}"),
                            )
                            runCatching { context.startActivity(reqIntent) }
                                .onFailure {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                    }
                                }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f)),
                    ) {
                        Text("Отключить оптимизацию батареи")
                    }
                }
            }
        }

        HorizontalDivider(color = CardBorderColor)

        Text("Ассистент Gemini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("Gemini API Key") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("Прокси / Base URL") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = {
                Text(
                    if (autoSwitch) {
                        "Приоритетная модель (старт с неё)"
                    } else {
                        "Принудительная модель"
                    },
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Автопереключение моделей", fontWeight = FontWeight.Medium)
                Text(
                    text = if (autoSwitch) {
                        "При лимите сам переходит на резерв и возвращается • сейчас: $activeModel"
                    } else {
                        "Принудительно только выбранная модель"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = autoSwitch, onCheckedChange = { autoSwitch = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Озвучивать ответы (TTS)")
            Switch(checked = speak, onCheckedChange = { speak = it })
        }

        Button(
            onClick = {
                gemini.updateConfig(
                    GeminiConfig(
                        apiKey = apiKey,
                        baseUrl = baseUrl,
                        model = model,
                        speakResponses = speak,
                        autoSwitchModels = autoSwitch,
                    ),
                )
                Toast.makeText(context, "Настройки ИИ сохранены!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("Сохранить настройки ИИ")
        }

        HorizontalDivider(color = CardBorderColor)

        Text("Мини-чат", fontWeight = FontWeight.SemiBold)
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.isUser) {
                            AccentBlue.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = (if (msg.isUser) "Вы: " else "Gemini: ") + msg.text,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                placeholder = { Text("Спросить Gemini...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    val q = promptInput.trim()
                    if (q.isNotEmpty() && !isBusy) {
                        applyConfigIfChanged()
                        promptInput = ""
                        scope.launch { gemini.ask(q, withGlassPhoto = false, tuneBudsManager = tuneBuds) }
                    }
                },
                enabled = !isBusy,
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить")
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

private fun formatDurationSec(totalSec: Long): String {
    val safe = totalSec.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
