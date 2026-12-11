package com.example.model

import android.net.Uri

enum class ThemeMode(val key: String) {
  DARK("dark"),
  LIGHT("light"),
  SYSTEM("system");

  companion object {
    fun fromKey(key: String?): ThemeMode =
      entries.firstOrNull { it.key == key } ?: DARK
  }
}

enum class AppLanguage(val code: String) {
  ARABIC("ar"),
  ENGLISH("en");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: ARABIC
  }
}

enum class RepeatMode {
  OFF,
  ALL,
  ONE
}

enum class SortOrder {
  TITLE,
  DATE_ADDED,
  DURATION,
  ARTIST
}

data class AudioTrack(
  val id: Long,
  val title: String,
  val artist: String,
  val album: String,
  val albumId: Long,
  val durationMs: Long,
  val sizeBytes: Long,
  val mimeType: String,
  val formatLabel: String,
  val contentUri: Uri,
  val albumArtUri: Uri?,
  val folderName: String,
  val folderPath: String,
  val dateAddedSec: Long,
  val displayName: String
)

data class AlbumGroup(
  val albumId: Long,
  val name: String,
  val artist: String,
  val artworkUri: Uri?,
  val tracks: List<AudioTrack>
)

data class ArtistGroup(
  val name: String,
  val albumCount: Int,
  val tracks: List<AudioTrack>
)

data class FolderGroup(
  val path: String,
  val name: String,
  val tracks: List<AudioTrack>
)

data class EqualizerPreset(
  val id: Long = 0,
  val name: String,
  val bandLevelsMb: List<Int>,
  val bassStrength: Int,
  val isBuiltIn: Boolean = false
)

data class EqualizerUiState(
  val isSupported: Boolean = true,
  val isEnabled: Boolean = false,
  val bandCount: Int = 5,
  val minLevelMb: Int = -1500,
  val maxLevelMb: Int = 1500,
  val centerFreqsHz: List<Int> = listOf(60, 230, 910, 3600, 14000),
  val bandLevelsMb: List<Int> = listOf(0, 0, 0, 0, 0),
  val bassBoostSupported: Boolean = true,
  val bassBoostEnabled: Boolean = false,
  val bassBoostStrength: Int = 400,
  val activePresetName: String = "Flat",
  val customPresets: List<EqualizerPreset> = emptyList()
)

data class SleepTimerState(
  val isActive: Boolean = false,
  val remainingMillis: Long = 0L,
  val totalMillis: Long = 0L
)

data class PlaybackUiState(
  val currentTrack: AudioTrack? = null,
  val queue: List<AudioTrack> = emptyList(),
  val currentIndex: Int = -1,
  val isPlaying: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val shuffleEnabled: Boolean = false,
  val repeatMode: RepeatMode = RepeatMode.OFF,
  val volumeFraction: Float = 0.75f,
  val errorMessage: String? = null
)
