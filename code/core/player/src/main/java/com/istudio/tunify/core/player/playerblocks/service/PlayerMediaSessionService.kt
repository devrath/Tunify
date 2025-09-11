package com.istudio.tunify.core.player.playerblocks.service

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.istudio.tunify.core.common.TunifyConstants.PIP_ACTION__PLAY_PAUSE
import com.istudio.tunify.core.player.playerblocks.analytics.PlayerAnalyticsListener
import com.istudio.tunify.core.player.playerblocks.analytics.createPlaybackStatsListener
import com.istudio.tunify.core.player.playerblocks.notification.NotificationProviderContract
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
@OptIn(UnstableApi::class)
class PlayerMediaSessionService : MediaSessionService() {

    @Inject lateinit var exoPlayer: ExoPlayer
    @Inject lateinit var notificationProviderContract: NotificationProviderContract
    @Inject lateinit var mediaSession: MediaSession
    private lateinit var notificationProvider: MediaNotification.Provider

    private var hasInitialized = false

    override fun onCreate() {
        super.onCreate()
        // Provide PiP + lock screen controls
        notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!hasInitialized) {
            hasInitialized = true
            initializeSession(intent)
            setAnalytics()
        }
        // Handle PiP actions
        handlePipActions(intent)
        return super.onStartCommand(intent, flags, startId)
    }

    private fun setAnalytics() {
        val analyticsListener = PlayerAnalyticsListener()
        val statsListener = createPlaybackStatsListener()

        exoPlayer.addAnalyticsListener(analyticsListener)
        exoPlayer.addAnalyticsListener(statsListener)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession = mediaSession

    override fun onDestroy() {
        mediaSession.apply {
            release()
            if (player.playbackState != Player.STATE_IDLE) {
                player.seekTo(0)
                player.playWhenReady = false
                player.stop()
            }
        }
        exoPlayer.release()
        super.onDestroy()
    }

    private fun initializeSession(intent: Intent?) {
        val controls = notificationProviderContract.provideCustomCommandLayout()
        val mediaNotificationProvider = notificationProviderContract.createMediaNotificationProvider(this)
        mediaSession.setCustomLayout(controls)
        setMediaNotificationProvider(mediaNotificationProvider)
    }

    private fun handlePipActions(intent: Intent?) {
        intent?.let {
            when (it.action) {
                PIP_ACTION__PLAY_PAUSE -> {
                    // Toggle play/pause state
                    if (mediaSession.player.isPlaying) {
                        mediaSession.player.pause()
                    } else {
                        mediaSession.player.play()
                    }
                }
            }
        }
    }
}