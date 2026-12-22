package com.toyota.tlinkdashboard.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.toyota.tlinkdashboard.data.model.DashboardDestination
import com.toyota.tlinkdashboard.data.model.DashboardSettings
import com.toyota.tlinkdashboard.data.model.DashboardUiState
import com.toyota.tlinkdashboard.data.model.DimMode
import com.toyota.tlinkdashboard.data.model.ExternalDisplayInfo
import com.toyota.tlinkdashboard.data.preferences.SettingsRepository
import com.toyota.tlinkdashboard.service.FloatingHomeService
import com.toyota.tlinkdashboard.service.MediaNotificationListenerService
import com.toyota.tlinkdashboard.util.AppLauncherHelper
import com.toyota.tlinkdashboard.util.DeviceStatusMonitor
import com.toyota.tlinkdashboard.util.PermissionHelper
import com.toyota.tlinkdashboard.util.SpeedMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val deviceStatusMonitor = DeviceStatusMonitor(application)
    private val speedMonitor = SpeedMonitor(application)

    private val _uiState = MutableStateFlow(
        DashboardUiState(
            settings = settingsRepo.load(),
            activeDimMode = settingsRepo.load().defaultDimMode,
            permissions = PermissionHelper.checkAll(application)
        )
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var speedJob: Job? = null
    private var toastJob: Job? = null

    init {
        observeDeviceStatus()
        observeMedia()
        refreshPermissionsAndSensors()
        loadInstalledApps()
    }

    private fun observeDeviceStatus() {
        viewModelScope.launch {
            deviceStatusMonitor.observeDeviceStatus().collect { status ->
                _uiState.update { it.copy(deviceStatus = status) }
            }
        }
    }

    private fun observeMedia() {
        viewModelScope.launch {
            MediaNotificationListenerService.mediaInfo.collect { info ->
                _uiState.update { it.copy(mediaInfo = info) }
            }
        }
    }

    fun refreshPermissionsAndSensors() {
        val ctx = getApplication<Application>()
        val perms = PermissionHelper.checkAll(ctx)
        _uiState.update { it.copy(permissions = perms) }

        if (perms.notificationListenerGranted) {
            MediaNotificationListenerService.refresh()
        }

        // Restart GPS speed observer sesuai status izin terbaru
        speedJob?.cancel()
        speedJob = viewModelScope.launch {
            speedMonitor.observeSpeed().collect { speed ->
                _uiState.update { it.copy(speedState = speed) }
            }
        }

        // Sinkronisasi Floating Home Service jika diaktifkan
        if (_uiState.value.settings.floatingButtonEnabled && perms.overlayGranted) {
            FloatingHomeService.start(ctx)
        } else if (!perms.overlayGranted && _uiState.value.settings.floatingButtonEnabled) {
            FloatingHomeService.stop(ctx)
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = AppLauncherHelper.loadInstalledApps(getApplication())
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    fun selectDestination(destination: DashboardDestination) {
        _uiState.update { it.copy(destination = destination) }
        if (destination == DashboardDestination.APP_DRAWER && _uiState.value.installedApps.isEmpty()) {
            loadInstalledApps()
        }
    }

    fun toggleDimmer() {
        _uiState.update { state ->
            val nextActive = !state.isDimmerActive
            val mode = if (state.externalDisplay.isConnected) {
                DimMode.FAKE_SCREEN_OFF
            } else {
                state.settings.defaultDimMode
            }
            state.copy(isDimmerActive = nextActive, activeDimMode = mode)
        }
    }

    fun exitDimmer() {
        _uiState.update { it.copy(isDimmerActive = false) }
    }

    fun switchDefaultDimMode() {
        val current = _uiState.value.settings.defaultDimMode
        val next = if (current == DimMode.FAKE_SCREEN_OFF) DimMode.DIMMER_ONLY else DimMode.FAKE_SCREEN_OFF
        val updated = _uiState.value.settings.copy(defaultDimMode = next)
        saveSettings(updated)
        showToast(
            if (next == DimMode.FAKE_SCREEN_OFF) {
                "Mode default: Fake Screen Off (AMOLED #000)"
            } else {
                "Mode default: Dimmer Saja (T-Link Mirroring)"
            }
        )
    }

    fun toggleBurnInClock() {
        val updated = _uiState.value.settings.copy(
            showBurnInClock = !_uiState.value.settings.showBurnInClock
        )
        saveSettings(updated)
    }

    fun toggleLiveMapWebView() {
        val updated = _uiState.value.settings.copy(
            useLiveMapWebView = !_uiState.value.settings.useLiveMapWebView
        )
        saveSettings(updated)
    }

    fun toggleFloatingButton() {
        val ctx = getApplication<Application>()
        val currentlyEnabled = _uiState.value.settings.floatingButtonEnabled
        val nextEnabled = !currentlyEnabled

        if (nextEnabled && !PermissionHelper.hasOverlayPermission(ctx)) {
            PermissionHelper.openOverlayPermissionSettings(ctx)
            showToast("Aktifkan izin Overlay agar tombol Floating Home bisa tampil")
            return
        }

        val updated = _uiState.value.settings.copy(floatingButtonEnabled = nextEnabled)
        saveSettings(updated)
        if (nextEnabled) {
            FloatingHomeService.start(ctx)
            showToast("Tombol Floating Home aktif")
        } else {
            FloatingHomeService.stop(ctx)
            showToast("Tombol Floating Home dimatikan")
        }
    }

    fun updateExternalDisplay(info: ExternalDisplayInfo) {
        _uiState.update { state ->
            state.copy(
                externalDisplay = info,
                isDimmerActive = if (info.isConnected) true else state.isDimmerActive,
                activeDimMode = if (info.isConnected) DimMode.FAKE_SCREEN_OFF else state.activeDimMode
            )
        }
    }

    fun saveSettings(settings: DashboardSettings) {
        settingsRepo.save(settings)
        _uiState.update {
            it.copy(
                settings = settings,
                activeDimMode = if (it.externalDisplay.isConnected) DimMode.FAKE_SCREEN_OFF else settings.defaultDimMode
            )
        }
        val ctx = getApplication<Application>()
        if (settings.floatingButtonEnabled && PermissionHelper.hasOverlayPermission(ctx)) {
            FloatingHomeService.start(ctx)
        } else if (!settings.floatingButtonEnabled) {
            FloatingHomeService.stop(ctx)
        }
    }

    fun setSettingsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = visible) }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            _uiState.update { it.copy(statusToast = message) }
            delay(2800L)
            _uiState.update { it.copy(statusToast = null) }
        }
    }
}
