package com.example.playback

import com.example.model.SleepTimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SleepTimerManager {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var timerJob: Job? = null

  private val _state = MutableStateFlow(SleepTimerState())
  val state: StateFlow<SleepTimerState> = _state.asStateFlow()

  fun startTimer(minutes: Int, onExpired: () -> Unit) {
    if (minutes <= 0) return
    timerJob?.cancel()
    val totalMs = minutes * 60_000L
    _state.value = SleepTimerState(
      isActive = true,
      remainingMillis = totalMs,
      totalMillis = totalMs
    )
    timerJob = scope.launch {
      var remaining = totalMs
      while (remaining > 0L) {
        delay(1000L)
        remaining = (remaining - 1000L).coerceAtLeast(0L)
        _state.value = SleepTimerState(
          isActive = remaining > 0L,
          remainingMillis = remaining,
          totalMillis = totalMs
        )
      }
      _state.value = SleepTimerState()
      onExpired()
    }
  }

  fun cancelTimer() {
    timerJob?.cancel()
    timerJob = null
    _state.value = SleepTimerState()
  }
}
