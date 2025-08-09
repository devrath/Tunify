package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlayerExtensions(
    isLiveStream: Boolean,
    isBuffering: Boolean,
    isSameNetwork: Boolean,
    onClickCarPlay: () -> Unit,
    onCastClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        LiveAntennaIndicator(
            modifier = Modifier.size(32.dp),
            isLive = isLiveStream,
            isBuffering = isBuffering
        )

        Spacer(modifier = Modifier.width(16.dp))

        CastButton(
            modifier = Modifier.size(32.dp),
            isSameNetwork = isSameNetwork,
            onCastClick = onCastClick
        )

        Spacer(modifier = Modifier.width(16.dp))

        /*IconButton(onClick = onClickCarPlay) {
            Icon(
                imageVector = Icons.Default.DirectionsCar,
                contentDescription = "Connect to Android Auto",
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }*/
    }
}