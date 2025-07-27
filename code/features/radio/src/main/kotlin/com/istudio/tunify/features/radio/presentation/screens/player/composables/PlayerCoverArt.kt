package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.istudio.tunify.core.model.RadioStation

@Composable
fun PlayerCoverArt(data: RadioStation) {
    if (data.favicon.isEmpty()) {
        VinylRecordDisc(
            Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(24.dp))
        )
    } else {
        AsyncImage(
            model = data.favicon,
            contentDescription = "Album Art",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(24.dp))
        )
    }
}
