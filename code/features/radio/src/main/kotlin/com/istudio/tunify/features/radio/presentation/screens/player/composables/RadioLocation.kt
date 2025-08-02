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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.istudio.tunify.core.model.RadioStation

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
                    .size(28.dp)
                    .padding(end = 8.dp)
            )

            // Location icon
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Location",
                tint = Color.White,
                modifier = Modifier
                    .size(18.dp)
                    .padding(end = 4.dp)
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
