package com.istudio.tunify.features.radio.presentation.screens.player.composables

import android.view.ContextThemeWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import androidx.mediarouter.media.MediaControlIntent
import androidx.mediarouter.media.MediaRouteSelector
import com.istudio.tunify.core.presentation.ui.TunifyOneActionAlert
import com.istudio.tunify.features.radio.R

@Composable
fun CastButton(
    modifier: Modifier = Modifier,
    isSameNetwork: Boolean,
    onCastClick: () -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    // Error dialog (unchanged)
    if (showDialog.value) {
        TunifyOneActionAlert(
            title = stringResource(id = R.string.str_casting_error_title),
            text = stringResource(id = R.string.str_casting_error_message),
            actionText = stringResource(id = R.string.str_action_ok),
            onConfirmButton = {
                showDialog.value = false
            },
            onDismissRequest = {
                showDialog.value = false
            }
        )
    }

    // Premium shell colors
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
    // Our overlay icon tint: readable in both light & dark
    val overlayIconTint =
        if (isSameNetwork) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (isSameNetwork) enabledBrush else disabledBrush, CircleShape)
            .border(1.dp, outline, CircleShape)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1) Native MediaRouteButton (kept fully clickable, but icon hidden via alpha)
        AndroidView(
            factory = { context ->
                val themedContext = ContextThemeWrapper(
                    context,
                    androidx.appcompat.R.style.Theme_AppCompat_Light
                )
                MediaRouteButton(themedContext).apply {
                    setBackgroundResource(0)

                    val selector = MediaRouteSelector.Builder()
                        .addControlCategory(MediaControlIntent.CATEGORY_REMOTE_PLAYBACK)
                        .addControlCategory(MediaControlIntent.CATEGORY_LIVE_AUDIO)
                        .addControlCategory(MediaControlIntent.CATEGORY_LIVE_VIDEO)
                        .build()
                    routeSelector = selector

                    setOnClickListener {
                        if (!isSameNetwork) {
                            showDialog.value = true
                        } else {
                            onCastClick()
                        }
                    }

                    // Hide the native icon so we can draw our own with correct contrast
                    alpha = 0f
                    // Still fully clickable despite alpha=0f
                    isClickable = true
                    isEnabled = true
                }
            },
            update = { btn ->
                // Keep clickable; we control visuals with our overlay icon
                btn.alpha = 0f
                btn.isClickable = true
                btn.isEnabled = true
            },
            modifier = Modifier
                .matchParentSize()
        )

        // 2) Our overlay icon — always high-contrast in both modes
        Icon(
            imageVector = Icons.Outlined.Cast,
            contentDescription = "Casting",
            tint = overlayIconTint
        )
    }
}
