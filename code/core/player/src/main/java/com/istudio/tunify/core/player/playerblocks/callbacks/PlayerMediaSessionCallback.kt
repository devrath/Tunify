package com.istudio.tunify.core.player.playerblocks.callbacks

import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession

class PlayerMediaSessionCallback(
    private val player: Player
) : MediaSession.Callback {

    @UnstableApi
    override fun onConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo
    ): MediaSession.ConnectionResult {
        val base = super.onConnect(session, controller)

        // Start from all and remove seek/skip commands → leaves Play/Pause only
        val playerCommands = Player.Commands.Builder()
            .addAllCommands()
            // Hide rewind/forward
            .remove(Player.COMMAND_SEEK_BACK)
            .remove(Player.COMMAND_SEEK_FORWARD)
            // Hide previous/next (playlist navigation)
            .remove(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            .remove(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            // Hide arbitrary seek (scrub-to position / media item)
            .remove(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
            .remove(Player.COMMAND_SEEK_TO_MEDIA_ITEM)
            .build()

        return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
            .setAvailableSessionCommands(base.availableSessionCommands)
            .setAvailablePlayerCommands(playerCommands)
            .build()
    }
}


