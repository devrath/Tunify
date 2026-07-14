package com.istudio.tunify.features.radio.presentation.screens.radiolist.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.istudio.tunify.core.presentation.designsystem.R
import com.istudio.tunify.core.presentation.designsystem.theme.previews.ThemePreviews
import com.istudio.tunify.features.radio.presentation.screens.player.composables.AudioVisualizer
import com.istudio.tunify.features.radio.presentation.screens.player.composables.RowAudioVisualizer

@Composable
fun RadioStationListCard(
    modifier: Modifier = Modifier,
    stationName: String,
    stationIconUrl: String?,
    countryName: String?,
    isPlaying: Boolean = false,
    metaText: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- Station Icon ---
        if (stationIconUrl.isNullOrBlank()) {
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = "$stationName icon",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            AsyncImage(
                model = stationIconUrl,
                contentDescription = "$stationName icon",
                placeholder = painterResource(R.mipmap.ic_launcher),
                error = painterResource(R.mipmap.ic_launcher),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // --- Station Details ---
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stationName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            countryName?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            metaText?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // --- Visualizer (shown only if playing) ---
        if (isPlaying) {
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(60.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                RowAudioVisualizer(
                    barCount = 5,
                    isPlaying = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                )
            }
        }
    }
}


@ThemePreviews
@Composable
fun RadioListCardContainerPreview() {
    MaterialTheme {
        RadioStationListCard(
            stationIconUrl = "",
            countryName = "Country Name",
            stationName =  "Radio Station Name",
            isPlaying = true
        )
    }
}
