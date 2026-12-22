package com.toyota.tlinkdashboard.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.toyota.tlinkdashboard.data.model.AppCategory
import com.toyota.tlinkdashboard.data.model.InstalledApp
import com.toyota.tlinkdashboard.data.model.NavAppPreference

object AppLauncherHelper {

    const val PKG_GOOGLE_MAPS = "com.google.android.apps.maps"
    const val PKG_WAZE = "com.waze"
    const val PKG_SPOTIFY = "com.spotify.music"
    const val PKG_YT_MUSIC = "com.google.android.apps.youtube.music"
    const val PKG_WHATSAPP = "com.whatsapp"
    const val PKG_WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    fun loadInstalledApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        return resolveInfos
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm).toString()
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                InstalledApp(
                    label = label,
                    packageName = pkg,
                    icon = icon,
                    category = categorizePackage(pkg, label)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val p = pkg.lowercase()
        val l = label.lowercase()
        return when {
            p.contains("maps") || p.contains("waze") || p.contains("nav") || l.contains("map") ->
                AppCategory.NAVIGATION
            p.contains("spotify") || p.contains("music") || p.contains("youtube") ||
                p.contains("joox") || p.contains("deezer") || p.contains("radio") ||
                p.contains("audio") || p.contains("podcast") ->
                AppCategory.MEDIA
            p.contains("whatsapp") || p.contains("dialer") || p.contains("phone") ||
                p.contains("contacts") || p.contains("telegram") || p.contains("mms") ||
                p.contains("messaging") || l.contains("telepon") || l.contains("pesan") ->
                AppCategory.COMMUNICATION
            else -> AppCategory.OTHER
        }
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun launchMusicApp(context: Context, activePackage: String? = null): Boolean {
        if (!activePackage.isNullOrBlank() && launchApp(context, activePackage)) return true
        if (launchApp(context, PKG_SPOTIFY)) return true
        if (launchApp(context, PKG_YT_MUSIC)) return true
        return false
    }

    fun launchDialer(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchWhatsApp(context: Context): Boolean {
        return launchApp(context, PKG_WHATSAPP) || launchApp(context, PKG_WHATSAPP_BUSINESS)
    }

    fun launchNavigation(
        context: Context,
        destination: String,
        preferred: NavAppPreference
    ): Boolean {
        val encoded = Uri.encode(destination)
        if (preferred == NavAppPreference.WAZE) {
            val wazeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("waze://?q=$encoded&navigate=yes")).apply {
                setPackage(PKG_WAZE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(wazeIntent) }.isSuccess) return true
        }

        val gmapsNavIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded")).apply {
            setPackage(PKG_GOOGLE_MAPS)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(gmapsNavIntent) }.isSuccess) return true

        val fallback = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(fallback)
            true
        }.getOrDefault(false)
    }

    fun openMapsSearch(context: Context, preferred: NavAppPreference): Boolean {
        if (preferred == NavAppPreference.WAZE && launchApp(context, PKG_WAZE)) return true
        if (launchApp(context, PKG_GOOGLE_MAPS)) return true
        return launchApp(context, PKG_WAZE)
    }
}
