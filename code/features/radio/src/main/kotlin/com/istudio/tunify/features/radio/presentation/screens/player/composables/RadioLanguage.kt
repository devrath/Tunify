package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews
import com.istudio.tunify.features.radio.R

@Composable
fun RadioLanguage(
    data: RadioStation,
    modifier: Modifier = Modifier
) {
    if (data.language.isBlank()) return

    BoxWithConstraints(modifier = modifier) {
        // Scale by available width, clamp to keep compact on small phones
        val scale = when {
            maxWidth < 320.dp -> 0.82f
            maxWidth < 360.dp -> 0.90f
            maxWidth < 400.dp -> 0.95f
            else -> 1.0f
        }

        val iconSize = (TunifyDimen.current.dimen18 * scale).coerceIn(14.dp, TunifyDimen.current.dimen18)
        val endPadding = (TunifyDimen.current.dimen4 * scale).coerceIn(2.dp, TunifyDimen.current.dimen4)

        // Scale titleLarge font size if specified; never enlarge beyond theme
        val titleLarge = MaterialTheme.typography.titleLarge.let { style ->
            if (style.fontSize.isSpecified) style.copy(fontSize = style.fontSize * scale.coerceAtMost(1f))
            else style
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = stringResource(R.string.str_language),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(iconSize)
                    .padding(end = endPadding)
            )

            Text(
                text = data.language,
                style = titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/* ---------------------------- Preview ---------------------------- */

@CompletePreviews
@Composable
private fun RadioLanguage_Preview() {
    TunifyAppTheme {
        RadioLanguage(
            data = RadioStation(
                id = "station-001",
                name = "BBC World Service",
                streamUrl = "https://example.com/stream.m3u8",
                homepage = "https://www.bbc.co.uk/worldserviceradio",
                favicon = "https://example.com/favicon.ico",
                country = "United Kingdom",
                countryCode = "GB",
                countryFlag = "🇬🇧",
                state = "England",
                language = "English – International Broadcast",
                tags = "news,world,public radio",
                codec = "AAC",
                bitrate = 128,
                votes = 5234,
                latitude = 51.5074,
                longitude = -0.1278,
                isFavourite = false
            )
        )
    }
}
