package com.istudio.tunify.features.radio.presentation.screens.player.composables
import android.content.Context
import android.view.ContextThemeWrapper
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import androidx.mediarouter.media.MediaControlIntent
import androidx.mediarouter.media.MediaRouteSelector

@Composable
fun CastButton(modifier: Modifier = Modifier) {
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
            }
        },
        modifier = modifier
            .padding(top = 8.dp)
            .size(32.dp)
    )
}