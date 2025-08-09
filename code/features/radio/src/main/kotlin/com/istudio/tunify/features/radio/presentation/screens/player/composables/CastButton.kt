package com.istudio.tunify.features.radio.presentation.screens.player.composables

import android.view.ContextThemeWrapper
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import androidx.mediarouter.media.MediaControlIntent
import androidx.mediarouter.media.MediaRouteSelector
import com.istudio.tunify.features.radio.R

@Composable
fun CastButton(
    modifier: Modifier = Modifier,
    isSameNetwork: Boolean,
    onCastClick: () -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    // This shows an error dialog if the devices are on different networks
    if (showDialog.value) {

        val castAlertTitle = stringResource(id = R.string.str_casting_error_title)
        val castAlertDescription = stringResource(id = R.string.str_casting_error_message)
        val alertActionText = stringResource(id = R.string.str_action_ok)

        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            title = { Text(castAlertTitle) },
            text = { Text(castAlertDescription) },
            confirmButton = {
                Button(onClick = { showDialog.value = false }) {
                    Text(alertActionText)
                }
            }
        )
    }

    // AndroidView with MediaRouteButton
    AndroidView(
        factory = { context ->
            val themedContext = ContextThemeWrapper(context, androidx.appcompat.R.style.Theme_AppCompat_Light)
            MediaRouteButton(themedContext).apply {
                val selector = MediaRouteSelector.Builder()
                    .addControlCategory(MediaControlIntent.CATEGORY_REMOTE_PLAYBACK)
                    .addControlCategory(MediaControlIntent.CATEGORY_LIVE_AUDIO)
                    .addControlCategory(MediaControlIntent.CATEGORY_LIVE_VIDEO)
                    .build()
                this.routeSelector = selector

                // Set the click listener to perform the action
                setOnClickListener {
                    // Check if the devices are on the same network
                    if (!isSameNetwork) {
                        // If not, show the error dialog and prevent casting
                        showDialog.value = true
                    } else {
                        // If on the same network, proceed with casting
                        onCastClick()  // This will initiate casting
                    }
                }
            }
        },
        modifier = modifier
            .size(32.dp)
    )
}
