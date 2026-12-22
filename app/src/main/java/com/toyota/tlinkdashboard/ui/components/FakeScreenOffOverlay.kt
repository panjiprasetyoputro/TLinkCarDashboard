package com.toyota.tlinkdashboard.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Overlay hitam pekat (#000000) khusus layar AMOLED untuk Fake Screen Off.
 * - Mekanisme keluar aman: Double Tap ATAU Long Press (2 detik) di sembarang area layar.
 * - Opsi Anti Burn-in: jam digital redup berukuran kecil yang bergeser posisi setiap 60 detik.
 */
@Composable
fun FakeScreenOffOverlay(
    showBurnInClock: Boolean,
    isExternalDisplayMode: Boolean,
    onToggleBurnInClock: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var showHint by remember { mutableStateOf(true) }
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var holdJob by remember { mutableStateOf<Job?>(null) }

    // Jam digital & posisi anti burn-in (bergeser setiap 60 detik)
    var timeText by remember { mutableStateOf(formatTime()) }
    var clockSlot by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(3500L)
        showHint = false
    }

    LaunchedEffect(showBurnInClock) {
        if (!showBurnInClock) return@LaunchedEffect
        while (true) {
            timeText = formatTime()
            delay(60_000L)
            clockSlot = (clockSlot + 1 + Random.nextInt(3)) % 9
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = holdProgress,
        animationSpec = tween(durationMillis = 80),
        label = "hold_progress"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        onExit()
                    },
                    onPress = {
                        isHolding = true
                        holdProgress = 0f
                        val job = scope.launch {
                            val totalMs = 2000L
                            val stepMs = 50L
                            var elapsed = 0L
                            while (elapsed < totalMs) {
                                delay(stepMs)
                                elapsed += stepMs
                                holdProgress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
                            }
                            onExit()
                        }
                        holdJob = job
                        tryAwaitRelease()
                        job.cancel()
                        holdJob = null
                        isHolding = false
                        holdProgress = 0f
                    }
                )
            }
    ) {
        val maxX = (constraints.maxWidth - 220).coerceAtLeast(1)
        val maxY = (constraints.maxHeight - 120).coerceAtLeast(1)

        // Posisi jam bergeser secara acak/siklik di grid 3x3 agar tidak memicu burn-in AMOLED
        if (showBurnInClock) {
            val col = clockSlot % 3
            val row = (clockSlot / 3) % 3
            val offsetX = (maxX * (0.15f + col * 0.35f)).roundToInt()
            val offsetY = (maxY * (0.18f + row * 0.32f)).roundToInt()

            Column(
                modifier = Modifier.offset { IntOffset(offsetX, offsetY) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeText,
                    color = Color(0xFF333840),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                )
                if (isExternalDisplayMode) {
                    Text(
                        text = "T-Link aktif di layar headunit",
                        color = Color(0xFF23272D),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Indikator lingkaran progres saat pengguna melakukan Long Press (2 detik)
        if (isHolding && animatedProgress > 0.05f) {
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(96.dp)) {
                    drawArc(
                        color = Color(0xFF222222),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF64B5F6),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "Tahan...",
                    color = Color(0xFF64B5F6),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Petunjuk singkat saat baru masuk mode Fake Screen Off (hilang otomatis dalam 3.5 detik)
        if (showHint) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0E0E0E))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isExternalDisplayMode) {
                        "Mode Layar HP Mati (Display Sekunder Aktif)"
                    } else {
                        "Fake Screen Off Aktif (AMOLED)"
                    },
                    color = Color(0xFF8892A0),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ketuk 2x atau tekan tahan 2 detik di mana saja untuk keluar",
                    color = Color(0xFF555E6B),
                    fontSize = 13.sp
                )
            }
        }

        // Toggle opsional jam minimal anti burn-in di sudut kanan bawah (sangat redup)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0A0A))
                .clickable(onClick = onToggleBurnInClock)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = "Toggle Jam Anti Burn-in",
                tint = if (showBurnInClock) Color(0xFF4F5966) else Color(0xFF282D34),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (showBurnInClock) "Jam: ON" else "Jam: OFF",
                color = if (showBurnInClock) Color(0xFF4F5966) else Color(0xFF282D34),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun formatTime(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
