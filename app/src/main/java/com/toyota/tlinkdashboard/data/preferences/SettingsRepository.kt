package com.toyota.tlinkdashboard.data.preferences

import android.content.Context
import com.toyota.tlinkdashboard.data.model.DashboardSettings
import com.toyota.tlinkdashboard.data.model.DimMode
import com.toyota.tlinkdashboard.data.model.NavAppPreference

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): DashboardSettings {
        val navName = prefs.getString(KEY_NAV_APP, NavAppPreference.GOOGLE_MAPS.name)
        val dimName = prefs.getString(KEY_DIM_MODE, DimMode.FAKE_SCREEN_OFF.name)
        return DashboardSettings(
            homeDestination = prefs.getString(KEY_HOME_DEST, "Rumah") ?: "Rumah",
            workDestination = prefs.getString(KEY_WORK_DEST, "Kantor") ?: "Kantor",
            preferredNavApp = runCatching { NavAppPreference.valueOf(navName!!) }
                .getOrDefault(NavAppPreference.GOOGLE_MAPS),
            showBurnInClock = prefs.getBoolean(KEY_BURN_IN_CLOCK, true),
            useLiveMapWebView = prefs.getBoolean(KEY_LIVE_MAP, false),
            floatingButtonEnabled = prefs.getBoolean(KEY_FLOATING_BTN, false),
            defaultDimMode = runCatching { DimMode.valueOf(dimName!!) }
                .getOrDefault(DimMode.FAKE_SCREEN_OFF)
        )
    }

    fun save(settings: DashboardSettings) {
        prefs.edit()
            .putString(KEY_HOME_DEST, settings.homeDestination.trim().ifEmpty { "Rumah" })
            .putString(KEY_WORK_DEST, settings.workDestination.trim().ifEmpty { "Kantor" })
            .putString(KEY_NAV_APP, settings.preferredNavApp.name)
            .putBoolean(KEY_BURN_IN_CLOCK, settings.showBurnInClock)
            .putBoolean(KEY_LIVE_MAP, settings.useLiveMapWebView)
            .putBoolean(KEY_FLOATING_BTN, settings.floatingButtonEnabled)
            .putString(KEY_DIM_MODE, settings.defaultDimMode.name)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "tlink_dashboard_prefs"
        private const val KEY_HOME_DEST = "home_destination"
        private const val KEY_WORK_DEST = "work_destination"
        private const val KEY_NAV_APP = "preferred_nav_app"
        private const val KEY_BURN_IN_CLOCK = "show_burn_in_clock"
        private const val KEY_LIVE_MAP = "use_live_map_webview"
        private const val KEY_FLOATING_BTN = "floating_button_enabled"
        private const val KEY_DIM_MODE = "default_dim_mode"
    }
}
