package com.toyota.tlinkdashboard.service

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.toyota.tlinkdashboard.data.model.MediaInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Service yang mendengarkan MediaSession aktif (Spotify, YouTube Music, dll.)
 * melalui NotificationListenerService + MediaSessionManager.
 */
class MediaNotificationListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateMediaInfo(activeController)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateMediaInfo(activeController)
        }

        override fun onSessionDestroyed() {
            refreshActiveSessions()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            selectBestController(controllers)
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        sessionManager = manager
        val component = ComponentName(this, MediaNotificationListenerService::class.java)
        try {
            manager?.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            val controllers = manager?.getActiveSessions(component)
            selectBestController(controllers)
        } catch (_: SecurityException) {
            _mediaInfo.value = MediaInfo()
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        cleanup()
        if (instance === this) {
            instance = null
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshActiveSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveSessions()
    }

    override fun onDestroy() {
        cleanup()
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    fun refreshActiveSessions() {
        val manager = sessionManager ?: return
        val component = ComponentName(this, MediaNotificationListenerService::class.java)
        try {
            selectBestController(manager.getActiveSessions(component))
        } catch (_: SecurityException) {
            _mediaInfo.value = MediaInfo()
        }
    }

    private fun selectBestController(controllers: List<MediaController>?) {
        if (controllers.isNullOrEmpty()) {
            detachController()
            _mediaInfo.value = MediaInfo()
            return
        }

        // Prioritaskan sesi yang sedang PLAYING, lalu BUFFERING/PAUSED
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            val st = it.playbackState?.state
            st == PlaybackState.STATE_BUFFERING || st == PlaybackState.STATE_PAUSED
        } ?: controllers.first()

        if (activeController?.sessionToken != chosen.sessionToken) {
            detachController()
            activeController = chosen
            chosen.registerCallback(controllerCallback)
        }
        updateMediaInfo(chosen)
    }

    private fun updateMediaInfo(controller: MediaController?) {
        if (controller == null) {
            _mediaInfo.value = MediaInfo()
            return
        }

        val metadata = controller.metadata
        val state = controller.playbackState?.state
        val isPlaying = state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Media Aktif"
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: resolveAppName(controller.packageName)
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
        val albumArt: Bitmap? = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

        _mediaInfo.value = MediaInfo(
            title = title,
            artist = artist,
            album = album,
            appName = resolveAppName(controller.packageName),
            packageName = controller.packageName,
            albumArt = albumArt,
            isPlaying = isPlaying,
            hasActiveSession = true
        )
    }

    private fun resolveAppName(pkg: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            when (pkg) {
                "com.spotify.music" -> "Spotify"
                "com.google.android.apps.youtube.music" -> "YT Music"
                else -> "Media"
            }
        }
    }

    private fun detachController() {
        try {
            activeController?.unregisterCallback(controllerCallback)
        } catch (_: Exception) {
        }
        activeController = null
    }

    private fun cleanup() {
        detachController()
        try {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {
        }
        sessionManager = null
    }

    companion object {
        private val _mediaInfo = MutableStateFlow(MediaInfo())
        val mediaInfo: StateFlow<MediaInfo> = _mediaInfo.asStateFlow()

        @Volatile
        private var instance: MediaNotificationListenerService? = null

        fun refresh() {
            instance?.refreshActiveSessions()
        }

        fun playPause() {
            val controller = instance?.activeController ?: return
            val state = controller.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        }

        fun skipToNext() {
            instance?.activeController?.transportControls?.skipToNext()
        }

        fun skipToPrevious() {
            instance?.activeController?.transportControls?.skipToPrevious()
        }

        fun activePackageName(): String? {
            return instance?.activeController?.packageName
        }
    }
}
