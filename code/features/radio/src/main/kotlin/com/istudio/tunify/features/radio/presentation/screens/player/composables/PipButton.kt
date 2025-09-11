package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.ui.TunifyOneActionAlert
import com.istudio.tunify.features.radio.R

@Composable
fun PipButton(
    modifier: Modifier = Modifier,
    isPipAvailable: Boolean,
    onPipClick: () -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }
    val pillHeight = 26.dp
    val iconSize   = pillHeight - 4.dp

    // Error dialog (unchanged)
    if (showDialog.value) {
        TunifyOneActionAlert(
            title = stringResource(id = R.string.str_pip_error_title),
            text = stringResource(id = R.string.str_pip_error_message),
            actionText = stringResource(id = R.string.str_action_ok),
            onConfirmButton = {
                showDialog.value = false
            },
            onDismissRequest = {
                showDialog.value = false
            }
        )
    }

    // Premium shell colors - matching CastButton
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
    val enabledBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary
        ),
        start = Offset.Zero,
        end = Offset(300f, 0f)
    )
    val disabledBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant
        )
    )
    // Our overlay icon tint: readable in both light & dark - matching CastButton
    val overlayIconTint = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    )
                )
            )
            .border(1.dp, outline, CircleShape)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        // Simple clickable area - matching CastButton approach
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null, // No ripple effect to match CastButton
                    onClick = {
                        if (!isPipAvailable) {
                            showDialog.value = true
                        } else {
                            onPipClick()
                        }
                    }
                )
        )

        // Our overlay icon - matching CastButton style
        Icon(
            imageVector = Icons.Outlined.PictureInPictureAlt,
            contentDescription = "Picture in Picture",
            tint = overlayIconTint,
            modifier = Modifier
                .size(iconSize - 2.dp)
                .graphicsLayer {
                    scaleX = 1.08f
                    scaleY = 1.08f
                }
        )
    }
}


@Preview
@Composable
fun PipButton_preview(){
    PipButton(
        isPipAvailable = true,
        onPipClick = {}
    )
}