package com.example.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import com.example.model.EqualizerPreset
import com.example.model.EqualizerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AudioEffectsManager {

  private var equalizer: Equalizer? = null
  private var bassBoost: BassBoost? = null
  private var currentSessionId: Int = 0

  private val _state = MutableStateFlow(EqualizerUiState())
  val state: StateFlow<EqualizerUiState> = _state.asStateFlow()

  val builtInPresets: List<EqualizerPreset> = listOf(
    EqualizerPreset(
      name = "Rock",
      bandLevelsMb = listOf(500, 300, -100, 350, 550),
      bassStrength = 550,
      isBuiltIn = true
    ),
    EqualizerPreset(
      name = "Pop",
      bandLevelsMb = listOf(-150, 300, 450, 250, -100),
      bassStrength = 350,
      isBuiltIn = true
    ),
    EqualizerPreset(
      name = "Classical",
      bandLevelsMb = listOf(450, 300, -100, 250, 450),
      bassStrength = 200,
      isBuiltIn = true
    ),
    EqualizerPreset(
      name = "Jazz",
      bandLevelsMb = listOf(350, 150, -150, 200, 400),
      bassStrength = 300,
      isBuiltIn = true
    ),
    EqualizerPreset(
      name = "Flat",
      bandLevelsMb = listOf(0, 0, 0, 0, 0),
      bassStrength = 0,
      isBuiltIn = true
    ),
    EqualizerPreset(
      name = "Bass",
      bandLevelsMb = listOf(750, 500, 100, -50, -100),
      bassStrength = 850,
      isBuiltIn = true
    )
  )

  fun attachToSession(audioSessionId: Int) {
    if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
    releaseEffects()
    currentSessionId = audioSessionId

    var eqSupported = false
    var numBands = _state.value.bandCount
    var minLevel = _state.value.minLevelMb
    var maxLevel = _state.value.maxLevelMb
    var freqs = _state.value.centerFreqsHz

    try {
      val eq = Equalizer(0, audioSessionId)
      equalizer = eq
      eqSupported = true
      numBands = eq.numberOfBands.toInt().coerceAtLeast(1)
      val range = eq.bandLevelRange
      minLevel = range[0].toInt()
      maxLevel = range[1].toInt()
      freqs = (0 until numBands).map { band ->
        (eq.getCenterFreq(band.toShort()) / 1000).coerceAtLeast(20)
      }
    } catch (_: Throwable) {
      equalizer = null
      eqSupported = false
    }

    var bbSupported = false
    try {
      val bb = BassBoost(0, audioSessionId)
      bassBoost = bb
      bbSupported = bb.strengthSupported
    } catch (_: Throwable) {
      bassBoost = null
      bbSupported = false
    }

    _state.update { current ->
      val resizedBands = resizeBands(current.bandLevelsMb, numBands, minLevel, maxLevel)
      current.copy(
        isSupported = eqSupported,
        bandCount = numBands,
        minLevelMb = minLevel,
        maxLevelMb = maxLevel,
        centerFreqsHz = freqs,
        bandLevelsMb = resizedBands,
        bassBoostSupported = bbSupported
      )
    }

    applyCurrentStateToHardware()
  }

  fun restoreSavedState(
    enabled: Boolean,
    presetName: String,
    bandLevelsMb: List<Int>,
    bassEnabled: Boolean,
    bassStrength: Int
  ) {
    _state.update { current ->
      val validBands = if (bandLevelsMb.isNotEmpty()) {
        resizeBands(bandLevelsMb, current.bandCount, current.minLevelMb, current.maxLevelMb)
      } else {
        current.bandLevelsMb
      }
      current.copy(
        isEnabled = enabled,
        activePresetName = presetName,
        bandLevelsMb = validBands,
        bassBoostEnabled = bassEnabled,
        bassBoostStrength = bassStrength.coerceIn(0, 1000)
      )
    }
    applyCurrentStateToHardware()
  }

  fun setEnabled(enabled: Boolean) {
    _state.update { it.copy(isEnabled = enabled) }
    applyCurrentStateToHardware()
  }

  fun setBandLevel(bandIndex: Int, levelMb: Int) {
    _state.update { current ->
      if (bandIndex !in current.bandLevelsMb.indices) return@update current
      val clamped = levelMb.coerceIn(current.minLevelMb, current.maxLevelMb)
      val updated = current.bandLevelsMb.toMutableList().apply { set(bandIndex, clamped) }
      current.copy(bandLevelsMb = updated, activePresetName = "Custom")
    }
    applyCurrentStateToHardware()
  }

  fun applyPreset(preset: EqualizerPreset) {
    _state.update { current ->
      val scaled = resizeBands(
        preset.bandLevelsMb,
        current.bandCount,
        current.minLevelMb,
        current.maxLevelMb
      )
      current.copy(
        isEnabled = true,
        bandLevelsMb = scaled,
        bassBoostEnabled = preset.bassStrength > 0,
        bassBoostStrength = preset.bassStrength.coerceIn(0, 1000),
        activePresetName = preset.name
      )
    }
    applyCurrentStateToHardware()
  }

  fun setBassBoostEnabled(enabled: Boolean) {
    _state.update { it.copy(bassBoostEnabled = enabled) }
    applyCurrentStateToHardware()
  }

  fun setBassBoostStrength(strength: Int) {
    _state.update {
      it.copy(
        bassBoostStrength = strength.coerceIn(0, 1000),
        bassBoostEnabled = if (strength > 0) true else it.bassBoostEnabled
      )
    }
    applyCurrentStateToHardware()
  }

  fun updateCustomPresets(presets: List<EqualizerPreset>) {
    _state.update { it.copy(customPresets = presets) }
  }

  private fun applyCurrentStateToHardware() {
    val snapshot = _state.value
    try {
      equalizer?.let { eq ->
        eq.enabled = snapshot.isEnabled
        if (snapshot.isEnabled) {
          val bands = eq.numberOfBands.toInt()
          for (i in 0 until bands) {
            val level = snapshot.bandLevelsMb.getOrElse(i) { 0 }
              .coerceIn(snapshot.minLevelMb, snapshot.maxLevelMb)
              .toShort()
            eq.setBandLevel(i.toShort(), level)
          }
        }
      }
    } catch (_: Throwable) {
      // Ignore hardware effect failure on unsupported audio routes
    }

    try {
      bassBoost?.let { bb ->
        val active = snapshot.isEnabled && snapshot.bassBoostEnabled
        bb.enabled = active
        if (active && bb.strengthSupported) {
          bb.setStrength(snapshot.bassBoostStrength.toShort())
        }
      }
    } catch (_: Throwable) {
      // Ignore hardware bass boost failure on unsupported routes
    }
  }

  private fun resizeBands(
    source: List<Int>,
    targetCount: Int,
    minLevel: Int,
    maxLevel: Int
  ): List<Int> {
    if (source.isEmpty()) return List(targetCount) { 0 }
    return List(targetCount) { idx ->
      val mappedIdx = if (targetCount == 1) 0 else (idx * (source.size - 1)) / (targetCount - 1)
      source[mappedIdx.coerceIn(source.indices)].coerceIn(minLevel, maxLevel)
    }
  }

  fun releaseEffects() {
    try {
      equalizer?.release()
    } catch (_: Throwable) {}
    try {
      bassBoost?.release()
    } catch (_: Throwable) {}
    equalizer = null
    bassBoost = null
    currentSessionId = 0
  }
}
