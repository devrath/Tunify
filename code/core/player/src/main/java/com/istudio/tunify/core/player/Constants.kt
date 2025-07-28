package com.istudio.tunify.core.player

import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi

object Constants {
    const val APP_TAG = "TynifyPlayer"
    const val PLAYBACK_CHANNEL_ID = "media_playback_channel"
    const val NOTIFICATION_ID = 101
    val CHANNEL_NAME = R.string.media_playback_channel_name

    @UnstableApi
    fun areSupportedMimeTypes(url: String) = when {
        url.endsWith(".m3u8", ignoreCase = true) -> MimeTypes.APPLICATION_M3U8
        url.endsWith(".mpd", ignoreCase = true) -> MimeTypes.APPLICATION_MPD

        url.endsWith(".mp4", ignoreCase = true) -> MimeTypes.VIDEO_MP4
        url.endsWith(".mkv", ignoreCase = true) -> MimeTypes.VIDEO_MATROSKA
        url.endsWith(".webm", ignoreCase = true) -> MimeTypes.VIDEO_WEBM
        url.endsWith(".ts", ignoreCase = true) -> MimeTypes.VIDEO_MP2T
        url.endsWith(".3gp", ignoreCase = true) -> MimeTypes.VIDEO_H263
        url.endsWith(".avi", ignoreCase = true) -> MimeTypes.VIDEO_AVI
        url.endsWith(".flv", ignoreCase = true) -> MimeTypes.VIDEO_FLV
        url.endsWith(".mpg", ignoreCase = true) -> MimeTypes.VIDEO_MPEG
        url.endsWith(".mpeg", ignoreCase = true) -> MimeTypes.VIDEO_MPEG
        url.endsWith(".mp2", ignoreCase = true) -> MimeTypes.VIDEO_PS

        url.endsWith(".aac", ignoreCase = true) -> MimeTypes.AUDIO_AAC
        url.endsWith(".mp3", ignoreCase = true) -> MimeTypes.AUDIO_MPEG
        url.endsWith(".flac", ignoreCase = true) -> MimeTypes.AUDIO_FLAC
        url.endsWith(".opus", ignoreCase = true) -> MimeTypes.AUDIO_OPUS
        url.endsWith(".ogg", ignoreCase = true) -> MimeTypes.AUDIO_OGG
        url.endsWith(".wav", ignoreCase = true) -> MimeTypes.AUDIO_WAV
        url.endsWith(".alac", ignoreCase = true) -> MimeTypes.AUDIO_ALAC
        url.endsWith(".amr", ignoreCase = true) -> MimeTypes.AUDIO_AMR
        url.endsWith(".ac3", ignoreCase = true) -> MimeTypes.AUDIO_AC3
        url.endsWith(".eac3", ignoreCase = true) -> MimeTypes.AUDIO_E_AC3

        url.endsWith(".vtt", ignoreCase = true) -> MimeTypes.TEXT_VTT
        url.endsWith(".srt", ignoreCase = true) -> MimeTypes.APPLICATION_SUBRIP

        else -> MimeTypes.AUDIO_UNKNOWN
    }
}