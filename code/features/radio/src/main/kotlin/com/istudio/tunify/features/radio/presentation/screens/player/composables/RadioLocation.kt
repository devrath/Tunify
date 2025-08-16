package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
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
import com.istudio.tunify.features.radio.R

@Composable
fun RadioLocation(data: RadioStation) {
    if(data.country.isNotBlank()){
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Country flag
            AsyncImage(
                model = data.countryFlag,
                contentDescription = "${data.country} flag",
                modifier = Modifier
                    .size(TunifyDimen.current.dimen28)
                    .padding(end = TunifyDimen.current.dimen8)
            )

            // Location icon
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = stringResource(R.string.str_location),
                tint = Color.White,
                modifier = Modifier
                    .size(TunifyDimen.current.dimen18)
                    .padding(end = TunifyDimen.current.dimen4)
            )

            // Country name
            Text(
                text = data.country,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
    }
}


@CompletePreviews
@Composable
private fun RadioLocation_Preview() {
    TunifyAppTheme {
        RadioLocation(
            data = previewStation().copy(
                // Use a real flag image URL for preview rendering
                country = "United Kingdom",
                countryCode = "GB",
                countryFlag = "https://flagcdn.com/w80/gb.png"
            )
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
    countryFlag = "https://flagcdn.com/w80/gb.png",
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
