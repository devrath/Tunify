@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.istudio.tunify.features.radio.R

@Composable
fun PlayerExtensions(
    isLiveStream: Boolean,
    isBuffering: Boolean,
    isSameNetwork: Boolean,
    pipSupported: Boolean,
    onPipClick: () -> Unit,
    onCastClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                PlainTooltip {
                    Text(
                        when {
                            isLiveStream -> stringResource(R.string.live_radio)
                            else -> stringResource(R.string.recorded_radio)
                        }
                    )
                }
            },
            state = rememberTooltipState()
        ) {
            LiveAntennaIndicator(
                modifier = Modifier.size(32.dp),
                isLive = isLiveStream,
                isBuffering = isBuffering
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                PlainTooltip { Text(stringResource(R.string.cast_to_device)) }
            },
            state = rememberTooltipState()
        ) {
            CastButton(
                modifier = Modifier.size(32.dp),
                isSameNetwork = isSameNetwork,
                onCastClick = onCastClick
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                PlainTooltip { Text(stringResource(R.string.pip_mode)) }
            },
            state = rememberTooltipState()
        ) {
            PipButton(
                modifier = Modifier.size(32.dp),
                isPipAvailable = pipSupported,
                onPipClick = onPipClick
            )
        }
    }
}
