package com.istudio.tunify.core.player.playerblocks.managers.timer

import kotlinx.coroutines.flow.StateFlow

interface SleepTimerManager {
    val remainingTimeMs: StateFlow<Long?>

    fun startTimer(durationMs: Long)
    fun cancelTimer()
    fun isTimerActive(): Boolean
    fun getFormattedRemainingTime(): String
    fun getRemainingMinutes(): Int
    fun getRemainingSeconds(): Int
    fun setOnTimerCompleteListenerMainThread(listener: () -> Unit)

    companion object {
        const val ONE_MINUTE_MS = 60 * 1000L
        const val FIVE_MINUTES_MS = 5 * 60 * 1000L
        const val THIRTY_MINUTES_MS = 30 * 60 * 1000L
        const val ONE_HOUR_MS = 60 * 60 * 1000L
    }
}