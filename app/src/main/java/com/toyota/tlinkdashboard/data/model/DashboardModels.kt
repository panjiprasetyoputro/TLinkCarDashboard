package com.toyota.tlinkdashboard.data.model

import android.graphics.Bitmap
import android.graphics.drawable.Drawable

enum class DashboardDestination {
    HOME,
    APP_DRAWER
}

enum class DimMode {
    /** Mode Dimmer standar (0.01f brightness) tanpa overlay hitam — aman untuk T-Link mirroring */
    DIMMER_ONLY,
    /** Mode Fake Screen Off (#000000 penuh + 0.01f brightness) — khusus layar AMOLED / Presentation */
    FAKE_SCREEN_OFF
}

enum class NavAppPreference(val label: String, val packageName: String) {
    GOOGLE_MAPS("Google Maps", "com.google.android.apps.maps"),
    WAZE("Waze", "com.waze")
}

data class MediaInfo(
    val title: String = "Belum ada musik",
    val artist: String = "Putar Spotify / YT Music",
    val album: String = "",
    val appName: String = "",
    val packageName: String = "",
    val albumArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val hasActiveSession: Boolean = false
)

data class DeviceStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val signalLevel: Int = 3, // 0..4
    val networkLabel: String = "4G",
    val isWifiConnected: Boolean = false
)

data class SpeedState(
    val speedKmh: Int = 0,
    val hasPermission: Boolean = false,
    val isGpsActive: Boolean = false,
    val accuracyMeters: Float = 0f,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class InstalledApp(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val category: AppCategory
)

enum class AppCategory(val label: String) {
    ALL("Semua"),
    NAVIGATION("Navigasi"),
    MEDIA("Musik"),
    COMMUNICATION("Komunikasi"),
    OTHER("Lainnya")
}

data class DashboardSettings(
    val homeDestination: String = "Rumah",
    val workDestination: String = "Kantor",
    val preferredNavApp: NavAppPreference = NavAppPreference.GOOGLE_MAPS,
    val showBurnInClock: Boolean = true,
    val useLiveMapWebView: Boolean = false,
    val floatingButtonEnabled: Boolean = false,
    val defaultDimMode: DimMode = DimMode.FAKE_SCREEN_OFF
)

data class PermissionStatus(
    val locationGranted: Boolean = false,
    val notificationListenerGranted: Boolean = false,
    val overlayGranted: Boolean = false
)

data class ExternalDisplayInfo(
    val isConnected: Boolean = false,
    val displayId: Int = -1,
    val displayName: String = ""
)

data class DashboardUiState(
    val destination: DashboardDestination = DashboardDestination.HOME,
    val isDimmerActive: Boolean = false,
    val activeDimMode: DimMode = DimMode.FAKE_SCREEN_OFF,
    val externalDisplay: ExternalDisplayInfo = ExternalDisplayInfo(),
    val mediaInfo: MediaInfo = MediaInfo(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val speedState: SpeedState = SpeedState(),
    val permissions: PermissionStatus = PermissionStatus(),
    val settings: DashboardSettings = DashboardSettings(),
    val installedApps: List<InstalledApp> = emptyList(),
    val isLoadingApps: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showPermissionsDialog: Boolean = false,
    val statusToast: String? = null
)
