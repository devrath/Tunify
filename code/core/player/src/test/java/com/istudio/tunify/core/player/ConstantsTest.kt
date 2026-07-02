package com.istudio.tunify.core.player

import androidx.media3.common.MimeTypes
import org.junit.Assert.assertEquals
import org.junit.Test

class ConstantsTest {

    @Test
    fun `hls and dash playlists map to correct mime types`() {
        assertEquals(MimeTypes.APPLICATION_M3U8, Constants.areSupportedMimeTypes("https://host/stream.m3u8"))
        assertEquals(MimeTypes.APPLICATION_MPD, Constants.areSupportedMimeTypes("https://host/stream.mpd"))
    }

    @Test
    fun `audio extensions map to correct mime types`() {
        assertEquals(MimeTypes.AUDIO_MPEG, Constants.areSupportedMimeTypes("https://host/stream.mp3"))
        assertEquals(MimeTypes.AUDIO_AAC, Constants.areSupportedMimeTypes("https://host/stream.aac"))
        assertEquals(MimeTypes.AUDIO_FLAC, Constants.areSupportedMimeTypes("https://host/stream.flac"))
    }

    @Test
    fun `extension matching is case insensitive`() {
        assertEquals(MimeTypes.AUDIO_MPEG, Constants.areSupportedMimeTypes("https://host/STREAM.MP3"))
    }

    @Test
    fun `unrecognized extension falls back to unknown audio mime type`() {
        assertEquals(MimeTypes.AUDIO_UNKNOWN, Constants.areSupportedMimeTypes("https://host/stream.xyz"))
    }

    @Test
    fun `url with no extension falls back to unknown audio mime type`() {
        assertEquals(MimeTypes.AUDIO_UNKNOWN, Constants.areSupportedMimeTypes("https://host/stream"))
    }
}
