package com.toyota.tlinkdashboard.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toyota.tlinkdashboard.data.model.DashboardDestination
import com.toyota.tlinkdashboard.data.model.DeviceStatus
import com.toyota.tlinkdashboard.data.model.DimMode
import com.toyota.tlinkdashboard.ui.theme.CoolwalkColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SideRail(
    destination: DashboardDestination,
    deviceStatus: DeviceStatus,
    isDimmerActive: Boolean,
    defaultDimMode: DimMode,
    hasExternalDisplay: Boolean,
    onSelectHome: () -> Unit,
    onSelectAppDrawer: () -> Unit,
    onToggleDimmer: () -> Unit,
    onSwitchDimMode: () -> Unit,
    onLaunchMaps: () -> Unit,
    onLaunchWaze: () -> Unit,
    onLaunchMusic: () -> Unit,
    onLaunchPhone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var timeText by remember { mutableStateOf(currentClockText()) }

    LaunchedEffect(Unit) {
        while (true) {
            timeText = currentClockText()
            delay(10_000L)
        }
    }

    Column(
        modifier = modifier
            .width(84.dp)
            .fillMaxHeight()
            .background(CoolwalkColors.SideRail)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Bagian atas: Jam digital besar + status baterai & sinyal
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = timeText,
                color = CoolwalkColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (deviceStatus.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.SignalCellular4Bar,
                    contentDescription = "Sinyal",
                    tint = if (deviceStatus.networkLabel == "Offline") CoolwalkColors.AccentRed else CoolwalkColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (deviceStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = "Baterai",
                    tint = when {
                        deviceStatus.isCharging -> CoolwalkColors.AccentGreenBright
                        deviceStatus.batteryPercent <= 20 -> CoolwalkColors.AccentRed
                        else -> CoolwalkColors.TextSecondary
                    },
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${deviceStatus.batteryPercent}%",
                    color = CoolwalkColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Bagian tengah: Pintasan aplikasi cepat (scroll aman untuk layar pendek)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            RailButton(
                icon = Icons.Rounded.Map,
                contentDescription = "Google Maps",
                tint = CoolwalkColors.AccentGreenBright,
                onClick = onLaunchMaps
            )
            RailButton(
                icon = Icons.Rounded.Navigation,
                contentDescription = "Waze",
                tint = CoolwalkColors.WazeBlue,
                onClick = onLaunchWaze
            )
            RailButton(
                icon = Icons.Rounded.MusicNote,
                contentDescription = "Musik",
                tint = CoolwalkColors.SpotifyGreen,
                onClick = onLaunchMusic
            )
            RailButton(
                icon = Icons.Rounded.Phone,
                contentDescription = "Telepon",
                tint = CoolwalkColors.AccentBlue,
                onClick = onLaunchPhone
            )
        }

        // Bagian bawah: Fake Screen Off / Dimmer, Home, dan App Drawer
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val dimActiveColor = if (isDimmerActive) CoolwalkColors.AccentAmber else CoolwalkColors.CardSurfaceElevated
            val dimIcon = if (defaultDimMode == DimMode.FAKE_SCREEN_OFF || hasExternalDisplay) {
                Icons.Rounded.Bedtime
            } else {
                Icons.Rounded.BrightnessLow
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(dimActiveColor)
                    .border(
                        width = if (isDimmerActive) 2.dp else 1.dp,
                        color = if (isDimmerActive) CoolwalkColors.AccentAmber else CoolwalkColors.CardBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .combinedClickable(
                        onClick = onToggleDimmer,
                        onLongClick = onSwitchDimMode
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = dimIcon,
                        contentDescription = "Fake Screen Off / Dimmer",
                        tint = if (isDimmerActive) Color.Black else CoolwalkColors.AccentAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (defaultDimMode == DimMode.FAKE_SCREEN_OFF || hasExternalDisplay) "OLED" else "DIM",
                        color = if (isDimmerActive) Color.Black else CoolwalkColors.TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            RailButton(
                icon = Icons.Rounded.Home,
                contentDescription = "Dashboard Utama",
                isActive = destination == DashboardDestination.HOME,
                onClick = onSelectHome
            )

            RailButton(
                icon = Icons.Rounded.Apps,
                contentDescription = "App Drawer",
                isActive = destination == DashboardDestination.APP_DRAWER,
                onClick = onSelectAppDrawer
            )
        }
    }
}

@Composable
private fun RailButton(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean = false,
    tint: Color = CoolwalkColors.TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActive) CoolwalkColors.AccentBlue else CoolwalkColors.CardSurfaceElevated)
            .border(
                width = 1.dp,
                color = if (isActive) CoolwalkColors.AccentBlue else CoolwalkColors.CardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isActive) Color.White else tint,
            modifier = Modifier.size(28.dp)
        )
    }
}

private fun currentClockText(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date())
}
