package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AlarmEntity
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MainViewModelFactory
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val app = application as RevAlarmApp
        val viewModel: MainViewModel by viewModels { MainViewModelFactory(app.repository) }

        setContent {
            MyApplicationTheme {
                RevAlarmAppScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevAlarmAppScreen(viewModel: MainViewModel) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var ringingAlarm by remember { mutableStateOf<AlarmEntity?>(null) }
    
    // Simulate current time passing every minute for our mockup triggers (we'll check every 3 seconds for speed in prototyping)
    var currentTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTimeMs = System.currentTimeMillis()
            
            // Check if any active alarm matches the current minute (rough simulation)
            val cal = Calendar.getInstance().apply { timeInMillis = currentTimeMs }
            val currentHour = cal.get(Calendar.HOUR_OF_DAY)
            val currentMin = cal.get(Calendar.MINUTE)
            
            val triggering = alarms.firstOrNull { it.isActive && it.hour == currentHour && it.minute == currentMin }
            if (triggering != null && ringingAlarm == null) {
                ringingAlarm = triggering
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (ringingAlarm == null) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Alarm")
                }
            }
        },
        bottomBar = {
            ImmersiveBottomNav()
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                AppTopBar()
                
                HeaderDashboard(currentTimeMs)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (alarms.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            "No Alarms Set.\nTap + to rev up.",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(alarms, key = { it.id }) { alarm ->
                            AlarmCard(
                                alarm = alarm,
                                onToggle = { viewModel.toggleAlarm(alarm) },
                                onDelete = { viewModel.deleteAlarm(alarm.id) }
                            )
                        }
                    }
                }
            }
            
            // Overlays
            if (showAddDialog) {
                AddAlarmDialog(
                    onDismiss = { showAddDialog = false },
                    onSave = { h, m, sound, theme ->
                        viewModel.addAlarm(h, m, sound, theme)
                        showAddDialog = false
                    }
                )
            }
            
            AnimatedVisibility(
                visible = ringingAlarm != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut()
            ) {
                ringingAlarm?.let {
                    AlarmRingingOverlay(
                        alarm = it,
                        onDismiss = { 
                            // Disable it so it doesn't immediately ring again
                            viewModel.toggleAlarm(it)
                            ringingAlarm = null 
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "NEXT IGNITION",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "07:30 ",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "AM",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
        
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ImmersiveBottomNav() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItem("Alarms", Icons.Filled.MusicNote, true)
        navItem("Widgets", Icons.Filled.Add, false) // Placeholder icons
        navItem("Garage", Icons.Filled.DirectionsCar, false)
        navItem("Profile", Icons.Filled.Settings, false)
    }
}

@Composable
fun navItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(32.dp)
                .background(
                    if (active) MaterialTheme.colorScheme.tertiary else Color.Transparent, 
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun HeaderDashboard(timeMs: Long) {
    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val secondsFmt = remember { SimpleDateFormat("ss", Locale.getDefault()) }
    val timeStr = formatter.format(Date(timeMs))
    val secStr = secondsFmt.format(Date(timeMs))
    
    // Simulate an RPM needle that pulses slightly like an idling engine
    val infiniteTransition = rememberInfiniteTransition(label = "idle")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "idlePulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        contentAlignment = Alignment.Center
    ) {
        // Tachometer ring
        Box(
            modifier = Modifier.size(240.dp)
                .background(Color.Transparent, CircleShape)
                .border(8.dp, MaterialTheme.colorScheme.surface, CircleShape)
        )
        // Red glow shadow simulation might need complex drawing, keeping simple for now
        
        Canvas(modifier = Modifier.size(200.dp)) {
            val strokeWidth = 1.dp.toPx()
            // Dashed border representation could go here, but we will keep our original sweeping arcs
            drawArc(
                color = Color(0xFF49454F).copy(alpha = 0.5f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            // Redline
            drawArc(
                color = Color(0xFFFF4500),
                startAngle = 340f,
                sweepAngle = 60f,
                useCenter = false,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            
            // Engine Needle
            val seconds = secStr.toIntOrNull() ?: 0
            val baseAngle = 140f + (seconds / 60f) * 260f
            val vibratedAngle = baseAngle + (idlePulse * 2f - 1f) // slight vibration
            val rad = Math.toRadians(vibratedAngle.toDouble())
            val length = size.width / 2.5f
            val endX = center.x + (cos(rad) * length).toFloat()
            val endY = center.y + (sin(rad) * length).toFloat()
            
            drawLine(
                color = Color(0xFFFF4500),
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            
            drawCircle(
                color = Color.White,
                radius = 8.dp.toPx(),
                center = center
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = 40.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = timeStr,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = ":$secStr",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
            }
            Text("RPM x1000", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, letterSpacing = 2.sp)
        }
    }
}

@Composable
fun AlarmCard(alarm: AlarmEntity, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = "Sound", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d AM", alarm.hour, alarm.minute),
                    color = if (alarm.isActive) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${alarm.soundName.uppercase()} • MON-FRI", 
                    color = if (alarm.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary, 
                    fontSize = 10.sp, 
                    fontWeight = FontWeight.Bold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.secondary)
            }
            
            Switch(
                checked = alarm.isActive,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.surface,
                    uncheckedTrackColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAlarmDialog(onDismiss: () -> Unit, onSave: (Int, Int, String, String) -> Unit) {
    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(30) }
    val sounds = listOf("V8 Muscle Rumble", "Turbo Spool", "V12 Exotic Scream", "Anti-Lag Pops")
    var selectedSound by remember { mutableStateOf(sounds[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
        titleContentColor = Color.White,
        title = {
            Text("Set Ignite Time", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Very simple mock time picker
                    NumberPicker(value = hour, range = 0..23, onValueChange = { hour = it })
                    Text(":", color = MaterialTheme.colorScheme.primary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    NumberPicker(value = minute, range = 0..59, onValueChange = { minute = it })
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text("EXHAUST SOUND", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                sounds.forEach { sound ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSound = sound }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (selectedSound == sound),
                            onClick = { selectedSound = sound },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(sound, color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(hour, minute, selectedSound, "Midnight Black") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)
            ) {
                Text("CANCEL")
            }
        }
    )
}

@Composable
fun NumberPicker(value: Int, range: IntRange, onValueChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = { 
            if (value > range.first) onValueChange(value - 1) else onValueChange(range.last) 
        }) {
            Text("▲", color = Color.Gray)
        }
        Text(
            text = String.format(Locale.getDefault(), "%02d", value),
            color = Color.White,
            fontSize = 32.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = { 
            if (value < range.last) onValueChange(value + 1) else onValueChange(range.first) 
        }) {
            Text("▼", color = Color.Gray)
        }
    }
}

@Composable
fun AlarmRingingOverlay(alarm: AlarmEntity, onDismiss: () -> Unit) {
    // Pulse background animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .clickable(enabled = false) {}, // intercept touches
        contentAlignment = Alignment.Center
    ) {
        // Red flashing gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(MaterialTheme.colorScheme.primary.copy(alpha = alpha * 0.5f), Color.Transparent)
                    )
                )
        )
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute),
                color = Color.White,
                fontSize = 72.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(
                "Revving: ${alarm.soundName.uppercase()}",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 18.sp,
                letterSpacing = 4.sp
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(64.dp)
                    .clip(CircleShape),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("TURN IGNITION OFF", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
