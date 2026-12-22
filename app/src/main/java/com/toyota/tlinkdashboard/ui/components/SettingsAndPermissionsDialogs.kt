package com.toyota.tlinkdashboard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.toyota.tlinkdashboard.data.model.DashboardSettings
import com.toyota.tlinkdashboard.data.model.DimMode
import com.toyota.tlinkdashboard.data.model.ExternalDisplayInfo
import com.toyota.tlinkdashboard.data.model.NavAppPreference
import com.toyota.tlinkdashboard.data.model.PermissionStatus
import com.toyota.tlinkdashboard.ui.theme.CoolwalkColors

@Composable
fun SettingsDialog(
    settings: DashboardSettings,
    permissions: PermissionStatus,
    externalDisplay: ExternalDisplayInfo,
    onDismiss: () -> Unit,
    onSaveSettings: (DashboardSettings) -> Unit,
    onRequestLocation: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenOverlaySettings: () -> Unit
) {
    var homeDest by remember { mutableStateOf(settings.homeDestination) }
    var workDest by remember { mutableStateOf(settings.workDestination) }
    var navPref by remember { mutableStateOf(settings.preferredNavApp) }
    var burnInClock by remember { mutableStateOf(settings.showBurnInClock) }
    var liveMap by remember { mutableStateOf(settings.useLiveMapWebView) }
    var floatingBtn by remember { mutableStateOf(settings.floatingButtonEnabled) }
    var defaultDim by remember { mutableStateOf(settings.defaultDimMode) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .clip(RoundedCornerShape(24.dp))
                .background(CoolwalkColors.CardSurface)
                .border(1.dp, CoolwalkColors.CardBorder, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pengaturan T-Link Dashboard",
                    color = CoolwalkColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CoolwalkColors.CardSurfaceElevated)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status External Display (Presentation API)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CoolwalkColors.CardSurfaceElevated)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (externalDisplay.isConnected) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (externalDisplay.isConnected) CoolwalkColors.AccentGreenBright else CoolwalkColors.AccentAmber
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (externalDisplay.isConnected) {
                                "Layar Sekunder Terdeteksi (${externalDisplay.displayName})"
                            } else {
                                "Mode Screen Mirroring (Layar Utama)"
                            },
                            color = CoolwalkColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (externalDisplay.isConnected) {
                                "Dashboard tampil di headunit, layar fisik HP menampilkan overlay hitam AMOLED."
                            } else {
                                "Gunakan Dimmer (0.01f) agar layar headunit tetap terang saat mirroring T-Link."
                            },
                            color = CoolwalkColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Alamat Navigasi Cepat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = homeDest,
                        onValueChange = { homeDest = it },
                        label = { Text("Tujuan Rumah") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoolwalkColors.AccentBlue,
                            unfocusedBorderColor = CoolwalkColors.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workDest,
                        onValueChange = { workDest = it },
                        label = { Text("Tujuan Kantor") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoolwalkColors.AccentGreen,
                            unfocusedBorderColor = CoolwalkColors.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Aplikasi Navigasi Utama
                Text(
                    text = "Aplikasi Navigasi Utama",
                    color = CoolwalkColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NavAppPreference.entries.forEach { option ->
                        val selected = navPref == option
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) CoolwalkColors.AccentBlue else CoolwalkColors.CardSurfaceElevated)
                                .clickable { navPref = option }
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Mode Default Tombol Redup / Fake Screen Off
                Text(
                    text = "Mode Default Tombol Bulan (Side Rail)",
                    color = CoolwalkColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        DimMode.FAKE_SCREEN_OFF to "Fake Off (AMOLED #000)",
                        DimMode.DIMMER_ONLY to "Dimmer Saja (Mirroring)"
                    ).forEach { (mode, label) ->
                        val selected = defaultDim == mode
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) CoolwalkColors.AccentAmber else CoolwalkColors.CardSurfaceElevated)
                                .clickable { defaultDim = mode }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) Color.Black else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                ToggleRow(
                    title = "Jam Anti Burn-in di Fake Screen Off",
                    subtitle = "Jam redup kecil bergeser posisi setiap 60 detik",
                    checked = burnInClock,
                    onCheckedChange = { burnInClock = it }
                )

                ToggleRow(
                    title = "Peta Live (WebView OpenStreetMap)",
                    subtitle = "Membutuhkan koneksi internet di HP",
                    checked = liveMap,
                    onCheckedChange = { liveMap = it }
                )

                ToggleRow(
                    title = "Tombol Floating Home (Draggable)",
                    subtitle = "Tetap tampil di atas Maps / Spotify untuk kembali cepat",
                    checked = floatingBtn,
                    onCheckedChange = { enabled ->
                        if (enabled && !permissions.overlayGranted) {
                            onOpenOverlaySettings()
                        } else {
                            floatingBtn = enabled
                        }
                    }
                )

                // Ringkasan Izin
                Text(
                    text = "Status Izin",
                    color = CoolwalkColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                PermissionRow(
                    label = "Lokasi / GPS (Speedometer)",
                    granted = permissions.locationGranted,
                    onAction = onRequestLocation
                )
                PermissionRow(
                    label = "Akses Notifikasi (Kontrol Musik)",
                    granted = permissions.notificationListenerGranted,
                    onAction = onOpenNotificationSettings
                )
                PermissionRow(
                    label = "Overlay di Atas Aplikasi (Floating Home)",
                    granted = permissions.overlayGranted,
                    onAction = onOpenOverlaySettings
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        onSaveSettings(
                            settings.copy(
                                homeDestination = homeDest.trim().ifEmpty { "Rumah" },
                                workDestination = workDest.trim().ifEmpty { "Kantor" },
                                preferredNavApp = navPref,
                                showBurnInClock = burnInClock,
                                useLiveMapWebView = liveMap,
                                floatingButtonEnabled = floatingBtn,
                                defaultDimMode = defaultDim
                            )
                        )
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoolwalkColors.AccentBlue),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Simpan Pengaturan", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CoolwalkColors.CardSurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = CoolwalkColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = CoolwalkColors.TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = CoolwalkColors.AccentBlue)
        )
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CoolwalkColors.CardSurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (granted) CoolwalkColors.AccentGreenBright else CoolwalkColors.AccentAmber,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = CoolwalkColors.TextPrimary, fontSize = 13.sp)
        }
        if (!granted) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CoolwalkColors.AccentBlue)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Izinkan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Text("Aktif", color = CoolwalkColors.AccentGreenBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
