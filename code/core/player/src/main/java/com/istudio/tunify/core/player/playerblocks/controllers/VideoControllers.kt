package com.istudio.tunify.core.player.playerblocks.controllers

import androidx.media3.session.MediaController

interface VideoMediaController {
    suspend fun initialize(): MediaController
    //fun getController(): MediaController?
    //fun release()
}