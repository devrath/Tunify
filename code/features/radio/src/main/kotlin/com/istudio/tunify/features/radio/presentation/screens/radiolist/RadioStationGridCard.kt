package com.istudio.tunify.features.radio.presentation.screens.radiolist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun RadioStationGridCard(
    stationName: String,
    stationIconUrl: String?,
    countryFlag: String?,
    countryName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomStart
        ) {
            // 1. Blurred Background Image
            if (stationIconUrl.isNullOrBlank()) {
                // If URL is missing, use the standard Image composable for the local resource
                Image(
                    painter = painterResource(id = com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        /*.blur(radius = 6.dp)*/
                )
            } else {
                // If URL is present, use AsyncImage to load it from the network
                AsyncImage(
                    model = stationIconUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        /*.blur(radius = 6.dp)*/
                )
            }

            // 2. Protective Scrim (gradient)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.9f)
                            )
                        )
                    )
            )

            // 3. Foreground Content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Apply the same logic for the foreground icon
                if (countryFlag.isNullOrBlank()) {
                    Image(
                        painter = painterResource(id = com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher),
                        contentDescription = "$stationName icon",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    AsyncImage(
                        model = countryFlag,
                        contentDescription = "$countryName icon",
                        placeholder = painterResource(com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher),
                        error = painterResource(com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = stationName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RadioStationGridCardPreview() {
    MaterialTheme {
        RadioStationGridCard(
            stationName = "BBC World Service",
            stationIconUrl = null, // or provide a sample image URL
            countryFlag = null, // or provide a sample image URL
            countryName = "USA", // or provide a sample image URL
            onClick = {},
            modifier = Modifier
                .padding(8.dp)
                .size(180.dp)
        )
    }
}