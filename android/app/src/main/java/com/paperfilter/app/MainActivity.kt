package com.paperfilter.app

import android.Manifest
import android.app.TimePickerDialog
import android.graphics.BitmapShader
import android.graphics.Shader
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.paperfilter.app.data.PaperPreset
import com.paperfilter.app.data.PaperSettings
import com.paperfilter.app.data.PaperSettingsRepository
import com.paperfilter.app.overlay.OverlayController
import com.paperfilter.app.overlay.PaperFilterMath
import com.paperfilter.app.overlay.PaperNoise
import com.paperfilter.app.schedule.AlarmScheduler
import com.paperfilter.app.ui.theme.PaperFilterTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = PaperSettingsRepository(this)
        setContent {
            PaperFilterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PaperFilterScreen(repository)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperFilterScreen(repository: PaperSettingsRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by repository.settings.collectAsState(initial = PaperSettings())

    var canDrawOverlays by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val needsNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    var notificationsGranted by remember {
        mutableStateOf(
            !needsNotificationPermission || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlays = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationsGranted = granted }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PreviewCard(settings, repository)

            if (!canDrawOverlays) {
                PermissionCard(
                    title = stringResource(R.string.permission_overlay_title),
                    body = stringResource(R.string.permission_overlay_body),
                    action = stringResource(R.string.permission_overlay_action),
                    onAction = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }
                )
            }

            if (!notificationsGranted) {
                PermissionCard(
                    title = stringResource(R.string.permission_notif_title),
                    body = stringResource(R.string.permission_notif_body),
                    action = stringResource(R.string.permission_notif_action),
                    onAction = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
            }

            PresetSection(settings, repository)
            TuningSection(settings, repository)
            ScheduleSection(settings, repository)

            Text(
                text = "Paper Filter puts a warm, matte paper layer over your whole screen — " +
                    "like a matte screen protector, but in software. It cuts blue light, " +
                    "softens glare and adds a gentle paper grain to everything you read, " +
                    "write or draw.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tip: open Quick Settings and add the \"Paper Filter\" tile for " +
                    "one-tap control, or let the schedule turn it on at night.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PreviewCard(
    settings: PaperSettings,
    repository: PaperSettingsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Live preview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            PaperPreview(
                settings = settings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { checked ->
                        scope.launch {
                            repository.setEnabled(checked)
                            if (checked) {
                                if (Settings.canDrawOverlays(context)) {
                                    OverlayController.start(context)
                                }
                            } else {
                                OverlayController.stop(context)
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (settings.enabled) "Filter is ON" else "Filter is OFF",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Draws over every app on your screen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    body: String,
    action: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun PresetSection(
    settings: PaperSettings,
    repository: PaperSettingsRepository
) {
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Paper type",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PaperPreset.entries.forEach { preset ->
                FilterChip(
                    selected = settings.presetName == preset.name,
                    onClick = { scope.launch { repository.applyPreset(preset) } },
                    label = { Text(preset.displayName) }
                )
            }
        }
        Text(
            text = PaperPreset.fromName(settings.presetName).description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TuningSection(
    settings: PaperSettings,
    repository: PaperSettingsRepository
) {
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Fine tune",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        SliderRow(
            label = "Warmth",
            description = "Less blue light, warmer paper",
            value = settings.warmth
        ) { scope.launch { repository.setWarmth(it) } }
        SliderRow(
            label = "Tint strength",
            description = "How much paper colour sits over the screen",
            value = settings.intensity
        ) { scope.launch { repository.setIntensity(it) } }
        SliderRow(
            label = "Paper grain",
            description = "Matte texture that softens glare",
            value = settings.grain
        ) { scope.launch { repository.setGrain(it) } }
        SliderRow(
            label = "Dimming",
            description = "Extra darkness for night reading",
            value = settings.dim
        ) { scope.launch { repository.setDim(it) } }
    }
}

@Composable
private fun SliderRow(
    label: String,
    description: String,
    value: Float,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = value, onValueChange = onChange, valueRange = 0f..1f)
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ScheduleSection(
    settings: PaperSettings,
    repository: PaperSettingsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Turn on automatically at night",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.scheduleEnabled,
                    onCheckedChange = { enabled ->
                        scope.launch {
                            repository.setScheduleEnabled(enabled)
                            if (enabled) {
                                AlarmScheduler.schedule(
                                    context,
                                    settings.scheduleStartMinutes,
                                    settings.scheduleEndMinutes
                                )
                            } else {
                                AlarmScheduler.cancel(context)
                            }
                        }
                    }
                )
            }

            if (settings.scheduleEnabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TimeField(
                        label = "On",
                        minutes = settings.scheduleStartMinutes
                    ) { minutes ->
                        scope.launch {
                            repository.setScheduleStart(minutes)
                            AlarmScheduler.schedule(
                                context,
                                minutes,
                                settings.scheduleEndMinutes
                            )
                        }
                    }
                    TimeField(
                        label = "Off",
                        minutes = settings.scheduleEndMinutes
                    ) { minutes ->
                        scope.launch {
                            repository.setScheduleEnd(minutes)
                            AlarmScheduler.schedule(
                                context,
                                settings.scheduleStartMinutes,
                                minutes
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeField(
    label: String,
    minutes: Int,
    onChange: (Int) -> Unit
) {
    val context = LocalContext.current
    OutlinedButton(onClick = {
        TimePickerDialog(
            context,
            { _, hour, minute -> onChange(hour * 60 + minute) },
            minutes / 60,
            minutes % 60,
            true
        ).show()
    }) {
        Text(text = "$label  ${String.format("%02d:%02d", minutes / 60, minutes % 60)}")
    }
}

@Composable
private fun PaperPreview(settings: PaperSettings, modifier: Modifier = Modifier) {
    val tint = remember(settings.warmth) { Color(PaperFilterMath.tintColor(settings.warmth)) }
    Box(modifier = modifier.background(Color(0xFFFCFBF5))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Text(
                text = "Reading sample",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Long reads feel easier when the screen behaves like paper. " +
                    "This preview shows the warm tint, matte grain and dimming that the " +
                    "filter adds over every app.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(tint.copy(alpha = settings.intensity))
        )
        if (settings.dim > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = settings.dim))
            )
        }
        GrainLayer(settings.grain, Modifier.matchParentSize())
    }
}

@Composable
private fun GrainLayer(grain: Float, modifier: Modifier = Modifier) {
    val bitmap = remember { PaperNoise.makeFine() }
    val brush = remember(bitmap) {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader =
                BitmapShader(
                    bitmap,
                    Shader.TileMode.REPEAT,
                    Shader.TileMode.REPEAT
                )
        }
    }
    Canvas(modifier = modifier) {
        drawRect(brush = brush, alpha = (grain * 0.40f).coerceIn(0f, 1f))
    }
}
