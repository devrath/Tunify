package com.istudio.tunify.core.common

object MimeTypeUtils {
    val SUPPORTED_FORMATS = listOf(
        // HLS/DASH
        ".m3u8", ".mpd",

        // Audio
        ".aac", ".mp3", ".flac", ".opus", ".ogg", ".wav", ".alac", ".amr", ".ac3", ".eac3",

        // Video
        ".mp4", ".mkv", ".webm", ".ts", ".3gp", ".avi", ".flv", ".mpeg", ".mpg", ".mp2",

        // Subtitles/Metadata
        ".vtt", ".srt"
    )
}