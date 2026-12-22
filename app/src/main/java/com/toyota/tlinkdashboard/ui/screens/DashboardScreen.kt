package com.toyota.tlinkdashboard.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toyota.tlinkdashboard.data.model.DashboardDestination
import com.toyota.tlinkdashboard.data.model.DashboardSettings
import com.toyota.tlinkdashboard.data.model.DashboardUiState
import com.toyota.tlinkdashboard.data.model.DimMode
import com.toyota.tlinkdashboard.data.model.InstalledApp
import com.toyota.tlinkdashboard.ui.components.FakeScreenOffOverlay
import com.toyota.tlinkdashboard.ui.components.MediaPlayerCard
import com.toyota.tlinkdashboard.ui.components.NavigationCard
import com.toyota.tlinkdashboard.ui.components.SettingsDialog
import com.toyota.tlinkdashboard.ui.components.SideRail
import com.toyota.tlinkdashboard.ui.components.SpeedAndShortcutsCard
import com.toyota.tlinkdashboard.ui.theme.CoolwalkColors

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    isPresentationInstance: Boolean = false,
    onSelectHome: () -> Unit,
    onSelectAppDrawer: () -> Unit,
    onToggleDimmer: () -> Unit,
    onSwitchDimMode: () -> Unit,
    onExitDimmer: () -> Unit,
    onToggleBurnInClock: () -> Unit,
    onLaunchMaps: () -> Unit,
    onLaunchWaze: () -> Unit,
    onLaunchMusic: () -> Unit,
    onLaunchPhone: () -> Unit,
    onLaunchWhatsApp: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateWork: () -> Unit,
    onOpenMapSearch: () -> Unit,
    onToggleLiveMap: () -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onGrantMediaPermission: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleFloatingButton: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissSettings: () -> Unit,
    onSaveSettings: (DashboardSettings) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CoolwalkColors.Background)
    ) {
        // Tata letak 3 kolom/zona utama ala Android Auto Coolwalk
        Row(modifier = Modifier.fillMaxSize()) {
            // Kolom 1: Side Rail kiri (~84dp)
            SideRail(
                destination = uiState.destination,
                deviceStatus = uiState.deviceStatus,
                isDimmerActive = uiState.isDimmerActive,
                defaultDimMode = uiState.settings.defaultDimMode,
                hasExternalDisplay = uiState.externalDisplay.isConnected,
                onSelectHome = onSelectHome,
                onSelectAppDrawer = onSelectAppDrawer,
                onToggleDimmer = onToggleDimmer,
                onSwitchDimMode = onSwitchDimMode,
                onLaunchMaps = onLaunchMaps,
                onLaunchWaze = onLaunchWaze,
                onLaunchMusic = onLaunchMusic,
                onLaunchPhone = onLaunchPhone
            )

            // Konten Utama: Home Dashboard (60% / 40%) atau App Drawer
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (uiState.destination) {
                    DashboardDestination.HOME -> {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Kolom 2: Panel Utama Kiri (~60%) - Navigasi
                            NavigationCard(
                                homeDestination = uiState.settings.homeDestination,
                                workDestination = uiState.settings.workDestination,
                                preferredNavApp = uiState.settings.preferredNavApp,
                                useLiveMapWebView = uiState.settings.useLiveMapWebView,
                                speedState = uiState.speedState,
                                onNavigateHome = onNavigateHome,
                                onNavigateWork = onNavigateWork,
                                onOpenSearch = onOpenMapSearch,
                                onToggleLiveMap = onToggleLiveMap,
                                onOpenSettings = onOpenSettings,
                                modifier = Modifier
                                    .weight(0.60f)
                                    .fillMaxHeight()
                            )

                            // Kolom 3: Panel Kanan (~40%) - Media Controller + Speedometer & Shortcut
                            Column(
                                modifier = Modifier
                                    .weight(0.40f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                MediaPlayerCard(
                                    mediaInfo = uiState.mediaInfo,
                                    hasNotificationListenerPermission = uiState.permissions.notificationListenerGranted,
                                    onGrantMediaPermission = onGrantMediaPermission,
                                    onPrevious = onMediaPrevious,
                                    onPlayPause = onMediaPlayPause,
                                    onNext = onMediaNext,
                                    onOpenMusicApp = onLaunchMusic,
                                    modifier = Modifier
                                        .weight(0.52f)
                                        .fillMaxSize()
                                )

                                SpeedAndShortcutsCard(
                                    speedState = uiState.speedState,
                                    onRequestLocationPermission = onRequestLocationPermission,
                                    onLaunchWhatsApp = onLaunchWhatsApp,
                                    onLaunchPhone = onLaunchPhone,
                                    modifier = Modifier
                                        .weight(0.48f)
                                        .fillMaxSize()
                                )
                            }
                        }
                    }

                    DashboardDestination.APP_DRAWER -> {
                        AppDrawerScreen(
                            apps = uiState.installedApps,
                            isLoading = uiState.isLoadingApps,
                            floatingButtonEnabled = uiState.settings.floatingButtonEnabled,
                            onLaunchApp = onLaunchInstalledApp,
                            onRefreshApps = onRefreshApps,
                            onToggleFloatingButton = onToggleFloatingButton
                        )
                    }
                }
            }
        }

        // Banner kecil saat mode Dimmer saja (mirroring) aktif — agar mudah dimatikan tanpa menggelapkan headunit
        if (!isPresentationInstance && uiState.isDimmerActive && uiState.activeDimMode == DimMode.DIMMER_ONLY) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD222222))
                    .clickable(onClick = onExitDimmer)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Mode Dimmer Aktif (0.01f) • Ketuk untuk kembalikan kecerahan",
                    color = CoolwalkColors.AccentAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Toast status singkat di bagian bawah
        uiState.statusToast?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xEE1F2937))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = msg,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Overlay Hitam Pekat #000000 penuh (khusus Fake Screen Off AMOLED pada layar HP)
        AnimatedVisibility(
            visible = !isPresentationInstance &&
                uiState.isDimmerActive &&
                uiState.activeDimMode == DimMode.FAKE_SCREEN_OFF,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FakeScreenOffOverlay(
                showBurnInClock = uiState.settings.showBurnInClock,
                isExternalDisplayMode = uiState.externalDisplay.isConnected,
                onToggleBurnInClock = onToggleBurnInClock,
                onExit = onExitDimmer
            )
        }

        // Dialog Pengaturan & Izin
        if (!isPresentationInstance && uiState.showSettingsDialog) {
            SettingsDialog(
                settings = uiState.settings,
                permissions = uiState.permissions,
                externalDisplay = uiState.externalDisplay,
                onDismiss = onDismissSettings,
                onSaveSettings = onSaveSettings,
                onRequestLocation = onRequestLocationPermission,
                onOpenNotificationSettings = onGrantMediaPermission,
                onOpenOverlaySettings = onOpenOverlaySettings
            )
        }
    }
}
