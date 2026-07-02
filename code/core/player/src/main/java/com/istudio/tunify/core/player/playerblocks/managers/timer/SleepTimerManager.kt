package com.istudio.tunify.core.player.playerblocks.managers.timer

import kotlinx.coroutines.flow.StateFlow

interface SleepTimerManager {
    val remainingTimeMs: StateFlow<Long?>

    fun startTimer(durationMs: Long)
    fun cancelTimer()
    fun setOnTimerCompleteListenerMainThread(listener: () -> Unit)
}