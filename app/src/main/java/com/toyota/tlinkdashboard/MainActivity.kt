package com.toyota.tlinkdashboard

import android.Manifest
import android.content.Context
import android.content.pm.ActivityInfo
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.toyota.tlinkdashboard.data.model.DashboardDestination
import com.toyota.tlinkdashboard.data.model.ExternalDisplayInfo
import com.toyota.tlinkdashboard.service.CarDisplayPresentation
import com.toyota.tlinkdashboard.service.MediaNotificationListenerService
import com.toyota.tlinkdashboard.ui.screens.DashboardScreen
import com.toyota.tlinkdashboard.ui.theme.TLinkCarDashboardTheme
import com.toyota.tlinkdashboard.util.AppLauncherHelper
import com.toyota.tlinkdashboard.util.PermissionHelper
import com.toyota.tlinkdashboard.viewmodel.DashboardViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DashboardViewModel by viewModels()

    private var displayManager: DisplayManager? = null
    private var presentation: CarDisplayPresentation? = null
    private var originalBrightness: Float = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshPermissionsAndSensors()
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = checkExternalDisplays()
        override fun onDisplayRemoved(displayId: Int) = checkExternalDisplays()
        override fun onDisplayChanged(displayId: Int) = checkExternalDisplays()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Paksa orientasi Sensor Landscape
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        // Simpan kecerahan awal sebelum mode Fake Screen Off / Dimmer dipakai
        originalBrightness = window.attributes.screenBrightness

        // Keep screen on selama T-Link aktif
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Izinkan gambar penuh sampai area notch/cutout
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val lp = window.attributes
            lp.layoutInDisplayCutoutMode =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            window.attributes = lp
        }

        enableEdgeToEdge()
        enterImmersiveFullscreen()

        // Pantau DisplayManager untuk deteksi layar sekunder (Presentation API)
        displayManager = getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        displayManager?.registerDisplayListener(displayListener, null)

        // Minta izin lokasi secara langsung jika belum diberikan
        if (!PermissionHelper.hasLocationPermission(this)) {
            requestLocationPermission()
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Sinkronisasi kecerahan layar HP otomatis (0.01f saat Fake Off/Dimmer aktif)
            LaunchedEffect(uiState.isDimmerActive) {
                applyScreenBrightness(dimmed = uiState.isDimmerActive)
                enterImmersiveFullscreen()
            }

            TLinkCarDashboardTheme {
                DashboardScreen(
                    uiState = uiState,
                    isPresentationInstance = false,
                    onSelectHome = { viewModel.selectDestination(DashboardDestination.HOME) },
                    onSelectAppDrawer = { viewModel.selectDestination(DashboardDestination.APP_DRAWER) },
                    onToggleDimmer = { viewModel.toggleDimmer() },
                    onSwitchDimMode = { viewModel.switchDefaultDimMode() },
                    onExitDimmer = { viewModel.exitDimmer() },
                    onToggleBurnInClock = { viewModel.toggleBurnInClock() },
                    onLaunchMaps = {
                        if (!AppLauncherHelper.launchApp(this, AppLauncherHelper.PKG_GOOGLE_MAPS)) {
                            viewModel.showToast("Google Maps tidak terinstal")
                        }
                    },
                    onLaunchWaze = {
                        if (!AppLauncherHelper.launchApp(this, AppLauncherHelper.PKG_WAZE)) {
                            viewModel.showToast("Waze tidak terinstal")
                        }
                    },
                    onLaunchMusic = {
                        val activePkg = MediaNotificationListenerService.activePackageName()
                        if (!AppLauncherHelper.launchMusicApp(this, activePkg)) {
                            viewModel.showToast("Spotify / YouTube Music tidak terinstal")
                        }
                    },
                    onLaunchPhone = {
                        if (!AppLauncherHelper.launchDialer(this)) {
                            viewModel.showToast("Aplikasi Telepon tidak tersedia")
                        }
                    },
                    onLaunchWhatsApp = {
                        if (!AppLauncherHelper.launchWhatsApp(this)) {
                            viewModel.showToast("WhatsApp tidak terinstal")
                        }
                    },
                    onNavigateHome = {
                        AppLauncherHelper.launchNavigation(
                            this,
                            uiState.settings.homeDestination,
                            uiState.settings.preferredNavApp
                        )
                    },
                    onNavigateWork = {
                        AppLauncherHelper.launchNavigation(
                            this,
                            uiState.settings.workDestination,
                            uiState.settings.preferredNavApp
                        )
                    },
                    onOpenMapSearch = {
                        AppLauncherHelper.openMapsSearch(this, uiState.settings.preferredNavApp)
                    },
                    onToggleLiveMap = { viewModel.toggleLiveMapWebView() },
                    onMediaPrevious = { MediaNotificationListenerService.skipToPrevious() },
                    onMediaPlayPause = { MediaNotificationListenerService.playPause() },
                    onMediaNext = { MediaNotificationListenerService.skipToNext() },
                    onGrantMediaPermission = { PermissionHelper.openNotificationListenerSettings(this) },
                    onRequestLocationPermission = { requestLocationPermission() },
                    onOpenOverlaySettings = { PermissionHelper.openOverlayPermissionSettings(this) },
                    onLaunchInstalledApp = { app ->
                        if (!AppLauncherHelper.launchApp(this, app.packageName)) {
                            viewModel.showToast("Tidak bisa membuka ${app.label}")
                        }
                    },
                    onRefreshApps = { viewModel.loadInstalledApps() },
                    onToggleFloatingButton = { viewModel.toggleFloatingButton() },
                    onOpenSettings = { viewModel.setSettingsDialogVisible(true) },
                    onDismissSettings = { viewModel.setSettingsDialogVisible(false) },
                    onSaveSettings = { viewModel.saveSettings(it) }
                )
            }
        }

        checkExternalDisplays()
    }

    override fun onResume() {
        super.onResume()
        enterImmersiveFullscreen()
        viewModel.refreshPermissionsAndSensors()
        checkExternalDisplays()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveFullscreen()
        }
    }

    override fun onDestroy() {
        displayManager?.unregisterDisplayListener(displayListener)
        dismissPresentation()
        super.onDestroy()
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun enterImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun applyScreenBrightness(dimmed: Boolean) {
        val lp = window.attributes
        lp.screenBrightness = if (dimmed) {
            0.01f
        } else {
            if (originalBrightness in 0f..1f) originalBrightness else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        window.attributes = lp
    }

    private fun checkExternalDisplays() {
        val manager = displayManager ?: return
        val externalDisplay = manager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            .firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

        if (externalDisplay != null) {
            viewModel.updateExternalDisplay(
                ExternalDisplayInfo(
                    isConnected = true,
                    displayId = externalDisplay.displayId,
                    displayName = externalDisplay.name ?: "External Display"
                )
            )
            if (presentation?.display?.displayId != externalDisplay.displayId) {
                dismissPresentation()
                val newPresentation = CarDisplayPresentation(this, externalDisplay) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    TLinkCarDashboardTheme {
                        DashboardScreen(
                            uiState = uiState,
                            isPresentationInstance = true,
                            onSelectHome = { viewModel.selectDestination(DashboardDestination.HOME) },
                            onSelectAppDrawer = { viewModel.selectDestination(DashboardDestination.APP_DRAWER) },
                            onToggleDimmer = { viewModel.toggleDimmer() },
                            onSwitchDimMode = { viewModel.switchDefaultDimMode() },
                            onExitDimmer = { viewModel.exitDimmer() },
                            onToggleBurnInClock = { viewModel.toggleBurnInClock() },
                            onLaunchMaps = { AppLauncherHelper.launchApp(this, AppLauncherHelper.PKG_GOOGLE_MAPS) },
                            onLaunchWaze = { AppLauncherHelper.launchApp(this, AppLauncherHelper.PKG_WAZE) },
                            onLaunchMusic = {
                                AppLauncherHelper.launchMusicApp(
                                    this,
                                    MediaNotificationListenerService.activePackageName()
                                )
                            },
                            onLaunchPhone = { AppLauncherHelper.launchDialer(this) },
                            onLaunchWhatsApp = { AppLauncherHelper.launchWhatsApp(this) },
                            onNavigateHome = {
                                AppLauncherHelper.launchNavigation(
                                    this,
                                    uiState.settings.homeDestination,
                                    uiState.settings.preferredNavApp
                                )
                            },
                            onNavigateWork = {
                                AppLauncherHelper.launchNavigation(
                                    this,
                                    uiState.settings.workDestination,
                                    uiState.settings.preferredNavApp
                                )
                            },
                            onOpenMapSearch = {
                                AppLauncherHelper.openMapsSearch(this, uiState.settings.preferredNavApp)
                            },
                            onToggleLiveMap = { viewModel.toggleLiveMapWebView() },
                            onMediaPrevious = { MediaNotificationListenerService.skipToPrevious() },
                            onMediaPlayPause = { MediaNotificationListenerService.playPause() },
                            onMediaNext = { MediaNotificationListenerService.skipToNext() },
                            onGrantMediaPermission = { PermissionHelper.openNotificationListenerSettings(this) },
                            onRequestLocationPermission = { requestLocationPermission() },
                            onOpenOverlaySettings = { PermissionHelper.openOverlayPermissionSettings(this) },
                            onLaunchInstalledApp = { app ->
                                AppLauncherHelper.launchApp(this, app.packageName)
                            },
                            onRefreshApps = { viewModel.loadInstalledApps() },
                            onToggleFloatingButton = { viewModel.toggleFloatingButton() },
                            onOpenSettings = { viewModel.setSettingsDialogVisible(true) },
                            onDismissSettings = { viewModel.setSettingsDialogVisible(false) },
                            onSaveSettings = { viewModel.saveSettings(it) }
                        )
                    }
                }
                presentation = newPresentation
                runCatching { newPresentation.show() }
            }
        } else {
            dismissPresentation()
            viewModel.updateExternalDisplay(ExternalDisplayInfo(isConnected = false))
        }
    }

    private fun dismissPresentation() {
        runCatching { presentation?.dismiss() }
        presentation = null
    }
}
