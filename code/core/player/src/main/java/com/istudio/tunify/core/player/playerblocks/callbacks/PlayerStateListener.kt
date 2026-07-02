package com.istudio.tunify.core.player.playerblocks.callbacks

import android.util.Log
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Player.PLAYBACK_SUPPRESSION_REASON_NONE
import androidx.media3.common.Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS
import androidx.media3.common.Player.PLAYBACK_SUPPRESSION_REASON_UNSUITABLE_AUDIO_OUTPUT
import androidx.media3.common.Player.PLAYBACK_SUPPRESSION_REASON_UNSUITABLE_AUDIO_ROUTE
import androidx.media3.datasource.HttpDataSource
import androidx.media3.session.MediaController
import com.istudio.tunify.core.player.Constants.APP_TAG
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor

class PlayerStateListener(
    private val controller: MediaController,
    private val networkMonitor: NetworkMonitor,
    private val onPlayerStateChanged: (PlayerState) -> Unit
): Player.Listener {

    override fun onPlaybackStateChanged(playbackState: Int) {
        when (playbackState) {
            Player.STATE_BUFFERING -> onPlayerStateChanged(PlayerState.PlayerBuffering)
            Player.STATE_READY -> onPlayerStateChanged(PlayerState.PlayerReady)
            Player.STATE_ENDED -> onPlayerStateChanged(PlayerState.PlayerEnded)
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        Log.d(APP_TAG, "isPlaying: $isPlaying")

        val suppressionReason = controller.playbackSuppressionReason
        val error = controller.playerError

        when {
            // Handle player error
            error != null -> {
                Log.e(APP_TAG, "Player error occurred: ${error.message}")
                onPlayerStateChanged(PlayerState.PlayerError.PlaybackError(error))
            }

            // Handle suppression due to reasons like audio focus loss
            suppressionReason != PLAYBACK_SUPPRESSION_REASON_NONE -> {
                Log.w(APP_TAG, "Playback suppressed. Reason: $suppressionReason")
                when (suppressionReason) {
                    PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS -> {
                        // Handle transient audio focus loss (e.g., another app has audio focus)
                        onPlayerStateChanged(PlayerState.PlayerSuppressed(suppressionReason))
                    }
                    PLAYBACK_SUPPRESSION_REASON_UNSUITABLE_AUDIO_OUTPUT -> {
                        // Handle unsuitable audio output (e.g., wrong type of output)
                        onPlayerStateChanged(PlayerState.PlayerSuppressed(suppressionReason))
                    }
                    else -> {
                        // Handle other suppression reasons
                        onPlayerStateChanged(PlayerState.PlayerSuppressed(suppressionReason))
                    }
                }
            }

            // Handle paused or waiting state
            !controller.playWhenReady -> {
                Log.d(APP_TAG, "Player is paused or waiting.")
                onPlayerStateChanged(PlayerState.PlayerPaused)
            }

            // Handle active playing state
            isPlaying -> {
                Log.d(APP_TAG, "Playback is active.")
                onPlayerStateChanged(PlayerState.PlayerPlaying)
            }

            // Handle idle state (not playing)
            else -> {
                Log.d(APP_TAG, "Player is idle.")
                onPlayerStateChanged(PlayerState.PlayerIdle)
            }
        }
    }


    override fun onPlayerError(error: PlaybackException) {
        // Check the type of error and handle accordingly
        when (val cause = error.cause) {
            is HttpDataSource.HttpDataSourceException -> {
                // Handle HTTP-specific errors
                when (cause) {
                    is HttpDataSource.InvalidResponseCodeException -> {
                        // Log HTTP error code (e.g., 404, 500)
                        Log.e(APP_TAG, "HTTP error code: ${cause.responseCode}")
                        // Update player state with the HTTP error
                        onPlayerStateChanged(PlayerState.PlayerError.HttpError(cause.responseCode, "Invalid HTTP Response"))
                    }
                    else -> {
                        if(networkMonitor.isConnected()){
                            // Log general HTTP error
                            Log.e(APP_TAG, "HTTP error: ${cause.message}")
                            // Update player state with the HTTP error
                            onPlayerStateChanged(PlayerState.PlayerError.HttpError(0, "HTTP Error: ${cause.message}"))
                        }else{
                            // Handle no internet connection error
                            Log.e(APP_TAG, "No internet connection: ${cause.message}")
                            // Update player state with no connectivity error
                            onPlayerStateChanged(PlayerState.PlayerError.NoConnectivity("Unable to connect to the internet"))
                        }
                    }
                }
            }
            is java.net.UnknownHostException -> {
                // Handle no internet connection error
                Log.e(APP_TAG, "No internet connection: ${cause.message}")
                // Update player state with no connectivity error
                onPlayerStateChanged(PlayerState.PlayerError.NoConnectivity("Unable to connect to the internet"))
            }
            is java.io.IOException -> {
                // Handle general I/O errors (e.g., network issues, file read/write issues)
                Log.e(APP_TAG, "IO error: ${cause.message}")
                // Update player state with the IO error
                onPlayerStateChanged(PlayerState.PlayerError.TimeoutError("Request timed out"))
            }
            else -> {
                // Handle generic playback errors
                Log.e(APP_TAG, "Playback error: ${error.message}")
                // Update player state with generic playback error
                onPlayerStateChanged(PlayerState.PlayerError.PlaybackError(error))
            }
        }
    }

    override fun onEvents(player: Player, events: Player.Events) {
        if (events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)) {
            Log.d(APP_TAG, "OnEvents: EVENT_PLAYBACK_STATE_CHANGED")
        }
    }
}

sealed class PlayerState {

    // Playback States
    data object PlayerReady : PlayerState()
    data object PlayerEnded : PlayerState()
    data object PlayerBuffering : PlayerState()
    data object PlayerIdle : PlayerState()
    data object PlayerPlaying : PlayerState()
    data object PlayerPaused : PlayerState()

    // Error States (Grouped under a common Error state category)
    sealed class PlayerError : PlayerState() {
        abstract val message: String
        data class PlaybackError(val exception: PlaybackException) : PlayerError() {
            override val message = exception.message ?: "Playback error"
        }
        data class NoConnectivity(override val message: String = "No connectivity") : PlayerError()
        data class HttpError(val responseCode: Int, override val message: String) : PlayerError()
        data class TimeoutError(override val message: String = "Request timed out") : PlayerError()
    }

    // Supplementary State (e.g., when playback is suppressed due to external factors like audio focus)
    data class PlayerSuppressed(val reason: Int) : PlayerState()
}