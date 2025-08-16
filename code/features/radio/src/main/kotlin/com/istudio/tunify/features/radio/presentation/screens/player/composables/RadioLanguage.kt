package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.features.radio.R

@Composable
fun RadioLanguage(data: RadioStation) {
    if(data.language.isNotBlank()){
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Language icon
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = stringResource(R.string.str_language),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(TunifyDimen.current.dimen18)
                    .padding(end = TunifyDimen.current.dimen4)
            )

            // Language name
            Text(
                text = data.language,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@CompletePreviews
@Composable
private fun TunifyErrorScreenPreview() {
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
                language = "English",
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

