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
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.ui.TunifyOneActionAlert
import com.istudio.tunify.features.radio.R

@Composable
fun PipButton(
    modifier: Modifier = Modifier,
    isPipAvailable: Boolean,
    onPipClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        TunifyOneActionAlert(
            title = stringResource(R.string.str_pip_error_title),
            text = stringResource(R.string.str_pip_error_message),
            actionText = stringResource(R.string.str_action_ok),
            onConfirmButton = { showDialog = false },
            onDismissRequest = { showDialog = false }
        )
    }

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
    val overlayIconTint =
        if (isPipAvailable) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (isPipAvailable) enabledBrush else disabledBrush, CircleShape)
            .border(1.dp, outline, CircleShape)
            .padding(6.dp)
            .semantics { contentDescription = "Enter Picture-in-Picture" },
        contentAlignment = Alignment.Center
    ) {
        // Full clickable area with new ripple API
        Box(
            Modifier
                .matchParentSize()
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        if (isPipAvailable) onPipClick() else showDialog = true
                    }
                )
        )

        Icon(
            imageVector = Icons.Outlined.PictureInPictureAlt,
            contentDescription = null,
            tint = overlayIconTint
        )
    }
}
