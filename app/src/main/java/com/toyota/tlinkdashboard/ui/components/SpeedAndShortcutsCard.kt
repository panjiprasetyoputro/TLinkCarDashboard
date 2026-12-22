package com.toyota.tlinkdashboard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toyota.tlinkdashboard.data.model.SpeedState
import com.toyota.tlinkdashboard.ui.theme.CoolwalkColors

@Composable
fun SpeedAndShortcutsCard(
    speedState: SpeedState,
    onRequestLocationPermission: () -> Unit,
    onLaunchWhatsApp: () -> Unit,
    onLaunchPhone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(CoolwalkColors.CardSurface)
            .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Kiri: Speedometer Digital GPS
        Box(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(CoolwalkColors.CardSurfaceElevated)
                .clickable(enabled = !speedState.hasPermission, onClick = onRequestLocationPermission),
            contentAlignment = Alignment.Center
        ) {
            val sweepFraction = (speedState.speedKmh / 160f).coerceIn(0f, 1f)
            val arcColor = when {
                !speedState.hasPermission -> CoolwalkColors.AccentAmber
                speedState.speedKmh >= 100 -> CoolwalkColors.AccentRed
                speedState.speedKmh >= 80 -> CoolwalkColors.AccentAmber
                else -> CoolwalkColors.AccentGreenBright
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                val stroke = 10.dp.toPx()
                val arcSize = minOf(size.width, size.height) - stroke
                val topLeft = Offset(
                    (size.width - arcSize) / 2f,
                    (size.height - arcSize) / 2f
                )

                drawArc(
                    color = Color(0xFF333B48),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                if (speedState.hasPermission) {
                    drawArc(
                        color = arcColor,
                        startAngle = 140f,
                        sweepAngle = 260f * sweepFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!speedState.hasPermission) {
                    Icon(
                        imageVector = Icons.Rounded.GpsOff,
                        contentDescription = "Izin Lokasi",
                        tint = CoolwalkColors.AccentAmber,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Izinkan GPS",
                        color = CoolwalkColors.AccentAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = speedState.speedKmh.toString(),
                        color = CoolwalkColors.TextPrimary,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 46.sp
                    )
                    Text(
                        text = "km/jam",
                        color = CoolwalkColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GpsFixed,
                            contentDescription = "Status GPS",
                            tint = if (speedState.isGpsActive) CoolwalkColors.AccentGreenBright else CoolwalkColors.AccentAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (speedState.isGpsActive) "GPS Aktif" else "Cari sinyal",
                            color = CoolwalkColors.TextTertiary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Kanan: Pintasan cepat WhatsApp & Telepon
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CoolwalkColors.AccentGreenDim)
                    .border(1.dp, CoolwalkColors.WhatsAppGreen.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onLaunchWhatsApp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Icons.Rounded.Chat,
                    contentDescription = "WhatsApp",
                    tint = CoolwalkColors.WhatsAppGreen,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "WhatsApp",
                    color = CoolwalkColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CoolwalkColors.AccentBlueDim)
                    .border(1.dp, CoolwalkColors.AccentBlue.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onLaunchPhone)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = "Telepon",
                    tint = CoolwalkColors.AccentBlue,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Telepon",
                    color = CoolwalkColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
