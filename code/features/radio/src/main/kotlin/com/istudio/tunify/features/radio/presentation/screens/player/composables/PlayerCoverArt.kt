@file:Suppress("PackageDirectoryMismatch")

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews
import com.istudio.tunify.features.radio.R

/**
 * PlayerCoverArt
 *
 * Sizes artwork based on the parent's available width using BoxWithConstraints.
 * Tight caps keep it from pushing other UI on small devices.
 */
@Composable
fun PlayerCoverArt(
    data: RadioStation,
    modifier: Modifier = Modifier,
    minSize: Dp = 112.dp,  // never smaller than this
    maxSize: Dp = 160.dp   // strict cap so it won't push other widgets
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Conservative fractions by available width (not screen config).
        val fraction = when {
            maxWidth < 360.dp -> 0.32f
            maxWidth < 400.dp -> 0.36f
            maxWidth < 600.dp -> 0.40f
            else -> 0.38f
        }

        // Compute target size from constraints and clamp between min/max.
        val targetSize: Dp = (maxWidth * fraction).coerceIn(minSize, maxSize)

        val artModifier = Modifier
            .size(targetSize)
            .align(Alignment.Center)
            .clip(RoundedCornerShape(TunifyDimen.current.dimen24))

        if (data.favicon.isBlank()) {
            VinylRecordDisc(artModifier)
            return@BoxWithConstraints
        }

        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(data.favicon)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(id = R.string.str_album_art),
            contentScale = ContentScale.Crop,
            modifier = artModifier,
            loading = { VinylRecordDisc(artModifier) },
            error   = { VinylRecordDisc(artModifier) }
        )
    }
}

/* ---------------------- Previews ---------------------- */

@CompletePreviews
@Composable
private fun PlayerCoverArt_WithImage_Preview() {
    TunifyAppTheme {
        PlayerCoverArt(
            data = previewStation().copy(favicon = "https://picsum.photos/600")
        )
    }
}

@CompletePreviews
@Composable
private fun PlayerCoverArt_VinylFallback_Preview() {
    TunifyAppTheme {
        PlayerCoverArt(
            data = previewStation().copy(favicon = "")
        )
    }
}

/* ------------------- Preview helpers ------------------- */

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
