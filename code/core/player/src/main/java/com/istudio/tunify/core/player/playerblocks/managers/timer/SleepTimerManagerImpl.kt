package com.istudio.tunify.core.player.playerblocks.managers.timer

import android.os.SystemClock
import com.istudio.tunify.core.common.scopes.qualifiers.ApplicationScope
import com.istudio.tunify.core.common.scopes.qualifiers.MainDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SleepTimerManagerImpl @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) : SleepTimerManager {

    private var timerJob: Job? = null

    private val _remainingTimeMs = MutableStateFlow<Long?>(null)
    override val remainingTimeMs: StateFlow<Long?> = _remainingTimeMs

    private var onTimerCompleteMainThread: (() -> Unit)? = null

    override fun setOnTimerCompleteListenerMainThread(listener: () -> Unit) {
        onTimerCompleteMainThread = listener
    }

    override fun startTimer(durationMs: Long) {
        cancelTimer()

        val endAt = SystemClock.elapsedRealtime() + durationMs
        timerJob = applicationScope.launch {
            while (true) {
                val remaining = endAt - SystemClock.elapsedRealtime()
                if (remaining > 0) {
                    _remainingTimeMs.value = remaining
                    delay(UPDATE_INTERVAL_MS)
                } else {
                    _remainingTimeMs.value = 0L
                    onTimerCompleteMainThread?.let { listener ->
                        withContext(mainDispatcher) {
                            listener()
                        }
                    }
                    _remainingTimeMs.value = null
                    break
                }
            }
        }
    }

    override fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _remainingTimeMs.value = null
    }

    override fun isTimerActive(): Boolean {
        return timerJob?.isActive == true
    }

    override fun getFormattedRemainingTime(): String {
        val remaining = _remainingTimeMs.value ?: return ""
        val minutes = (remaining / 1000) / 60
        val seconds = (remaining / 1000) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun getRemainingMinutes(): Int {
        val remaining = _remainingTimeMs.value ?: return 0
        return ((remaining / 1000) / 60).toInt()
    }

    override fun getRemainingSeconds(): Int {
        val remaining = _remainingTimeMs.value ?: return 0
        return ((remaining / 1000) % 60).toInt()
    }

    companion object {
        private const val UPDATE_INTERVAL_MS = 1000L
    }
}

// Extension properties
val SleepTimerManager.isRunning: Boolean get() = this.isTimerActive()

val SleepTimerManager.remainingMinutes: Int get() = this.getRemainingMinutes()

val SleepTimerManager.remainingSeconds: Int get() = this.getRemainingSeconds()

val SleepTimerManager.formattedTime: String get() = this.getFormattedRemainingTime()

// Extension function for formatted time with prefix
fun SleepTimerManager.getFormattedTimeWithPrefix(prefix: String = "Time left: "): String {
    val time = this.getFormattedRemainingTime()
    return if (time.isNotEmpty()) "$prefix$time" else ""
}

// Extension function to check if timer has specific time remaining
fun SleepTimerManager.hasLessThan(minutes: Int): Boolean {
    return this.getRemainingMinutes() < minutes && this.isTimerActive()
}