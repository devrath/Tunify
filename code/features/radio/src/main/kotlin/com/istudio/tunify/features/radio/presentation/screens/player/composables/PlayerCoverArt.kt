package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews
import com.istudio.tunify.features.radio.R

private val artSize = 300.dp

@Composable
fun PlayerCoverArt(data: RadioStation) {
    val modifier = Modifier
        .size(artSize)
        .clip(RoundedCornerShape(TunifyDimen.current.dimen24))

    // If there's no URL at all, show the disc immediately.
    if (data.favicon.isBlank()) {
        VinylRecordDisc(modifier)
        return
    }

    // Try to load the image; on error, show the disc.
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(data.favicon)
            .crossfade(true)
            .build(),
        contentDescription = stringResource(id = R.string.str_album_art),
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = {
            // Optional: while loading, also show the disc (or your own placeholder)
            VinylRecordDisc(modifier)
        },
        error = {
            // If the image fails to load, show the disc.
            VinylRecordDisc(modifier)
        }
    )
}


@CompletePreviews
@Composable
private fun PlayerCoverArt_WithImage_Preview() {
    TunifyAppTheme {
        PlayerCoverArt(
            data = previewStation().copy(
                // Any valid image URL is fine for preview
                favicon = "https://picsum.photos/600"
            )
        )
    }
}

@CompletePreviews
@Composable
private fun PlayerCoverArt_VinylFallback_Preview() {
    TunifyAppTheme {
        // Empty favicon triggers the VinylRecordDisc path
        PlayerCoverArt(
            data = previewStation().copy(favicon = "")
        )
    }
}

// --- Preview helpers ---
private fun previewStation() = RadioStation(
    id = "station-001",
    name = "BBC World Service",
    streamUrl = "https://example.com/stream.m3u8",
    homepage = "https://www.bbc.co.uk/worldserviceradio",
    favicon = "https://example.com/favicon.ico",
    country = "United Kingdom",
    countryCode = "GB",
    countryFlag = "🇬🇧",
    state = "England",
    language = "English",
    tags = "news,world,public radio",
    codec = "AAC",
    bitrate = 128,
    votes = 5234,
    latitude = 51.5074,
    longitude = -0.1278,
    isFavourite = false
)
