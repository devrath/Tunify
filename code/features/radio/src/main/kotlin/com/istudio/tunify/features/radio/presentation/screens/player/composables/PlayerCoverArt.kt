package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.features.radio.R

@Composable
fun PlayerCoverArt(data: RadioStation) {
    if (data.favicon.isEmpty()) {
        VinylRecordDisc(
            Modifier
                .size(TunifyDimen.current.dimen300)
                .clip(RoundedCornerShape(TunifyDimen.current.dimen24))
        )
    } else {
        AsyncImage(
            model = data.favicon,
            contentDescription = stringResource(id = R.string.str_album_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(TunifyDimen.current.dimen300)
                .clip(RoundedCornerShape(TunifyDimen.current.dimen24))
        )
    }
}
