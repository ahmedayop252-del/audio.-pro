package com.example.ui.viewmodel

import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AudioProApp
import com.example.data.local.PlaylistWithTrackIds
import com.example.data.preferences.UserPreferences
import com.example.model.AlbumGroup
import com.example.model.AppLanguage
import com.example.model.ArtistGroup
import com.example.model.AudioTrack
import com.example.model.EqualizerPreset
import com.example.model.EqualizerUiState
import com.example.model.FolderGroup
import com.example.model.PlaybackUiState
import com.example.model.SleepTimerState
import com.example.model.SortOrder
import com.example.model.ThemeMode
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

sealed class UiStatusEvent {
  data class ScanComplete(val count: Int) : UiStatusEvent()
  data class TimerStarted(val minutes: Int) : UiStatusEvent()
}

data class LibraryState(
  val hasAudioPermission: Boolean = false,
  val isScanning: Boolean = false,
  val tracks: List<AudioTrack> = emptyList(),
  val albums: List<AlbumGroup> = emptyList(),
  val artists: List<ArtistGroup> = emptyList(),
  val folders: List<FolderGroup> = emptyList(),
  val searchQuery: String = "",
  val sortOrder: SortOrder = SortOrder.DATE_ADDED
)

@OptIn(FlowPreview::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val container = (application as AudioProApp).container
  private val prefsRepo = container.preferencesRepository
  private val libraryRepo = container.libraryRepository
  val playbackController = container.playbackController
  val effectsManager = container.audioEffectsManager
  private val sleepTimerManager = container.sleepTimerManager

  val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
    .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

  val playbackState: StateFlow<PlaybackUiState> = playbackController.uiState
  val equalizerState: StateFlow<EqualizerUiState> = effectsManager.state
  val sleepTimerState: StateFlow<SleepTimerState> = sleepTimerManager.state

  val favoriteIds: StateFlow<Set<Long>> = libraryRepo.favoriteIdsFlow
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

  val playlists: StateFlow<List<PlaylistWithTrackIds>> = libraryRepo.playlistsFlow
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  private val _rawTracks = MutableStateFlow<List<AudioTrack>>(emptyList())
  private val _isScanning = MutableStateFlow(false)
  private val _hasPermission = MutableStateFlow(checkAudioPermission())
  private val _searchQuery = MutableStateFlow("")
  private val _sortOrder = MutableStateFlow(SortOrder.DATE_ADDED)
  private val _statusEvent = MutableStateFlow<UiStatusEvent?>(null)
  val statusEvent: StateFlow<UiStatusEvent?> = _statusEvent.asStateFlow()

  val libraryState: StateFlow<LibraryState> = combine(
    _hasPermission,
    _isScanning,
    _rawTracks,
    _searchQuery,
    _sortOrder
  ) { hasPerm, scanning, tracks, query, sort ->
    val sorted = when (sort) {
      SortOrder.TITLE -> tracks.sortedBy { it.title.lowercase(Locale.ROOT) }
      SortOrder.DATE_ADDED -> tracks.sortedByDescending { it.dateAddedSec }
      SortOrder.DURATION -> tracks.sortedByDescending { it.durationMs }
      SortOrder.ARTIST -> tracks.sortedBy { it.artist.lowercase(Locale.ROOT) }
    }
    val filtered = if (query.isBlank()) {
      sorted
    } else {
      val q = query.trim().lowercase(Locale.ROOT)
      sorted.filter {
        it.title.lowercase(Locale.ROOT).contains(q) ||
          it.artist.lowercase(Locale.ROOT).contains(q) ||
          it.album.lowercase(Locale.ROOT).contains(q)
      }
    }

    val albums = tracks.groupBy { it.albumId to it.album }
      .map { (key, albumTracks) ->
        AlbumGroup(
          albumId = key.first,
          name = key.second,
          artist = albumTracks.firstOrNull()?.artist ?: "",
          artworkUri = albumTracks.firstNotNullOfOrNull { it.albumArtUri },
          tracks = albumTracks.sortedBy { it.title.lowercase(Locale.ROOT) }
        )
      }
      .sortedBy { it.name.lowercase(Locale.ROOT) }

    val artists = tracks.groupBy { it.artist }
      .map { (artistName, artistTracks) ->
        ArtistGroup(
          name = artistName,
          albumCount = artistTracks.map { it.albumId }.distinct().size,
          tracks = artistTracks.sortedBy { it.title.lowercase(Locale.ROOT) }
        )
      }
      .sortedBy { it.name.lowercase(Locale.ROOT) }

    val folders = tracks.groupBy { it.folderPath to it.folderName }
      .map { (key, folderTracks) ->
        FolderGroup(
          path = key.first,
          name = key.second,
          tracks = folderTracks.sortedBy { it.title.lowercase(Locale.ROOT) }
        )
      }
      .sortedBy { it.name.lowercase(Locale.ROOT) }

    LibraryState(
      hasAudioPermission = hasPerm,
      isScanning = scanning,
      tracks = filtered,
      albums = albums,
      artists = artists,
      folders = folders,
      searchQuery = query,
      sortOrder = sort
    )
  }.stateIn(viewModelScope, SharingStarted.Eagerly, LibraryState(hasAudioPermission = _hasPermission.value))

  val allTracksUnfiltered: StateFlow<List<AudioTrack>> = _rawTracks.asStateFlow()

  init {
    viewModelScope.launch {
      val initialPrefs = prefsRepo.preferencesFlow.first()
      val savedBands = initialPrefs.eqBandLevelsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
      effectsManager.restoreSavedState(
        enabled = initialPrefs.eqEnabled,
        presetName = initialPrefs.eqPresetName,
        bandLevelsMb = savedBands,
        bassEnabled = initialPrefs.bassBoostEnabled,
        bassStrength = initialPrefs.bassBoostStrength
      )
    }

    viewModelScope.launch {
      libraryRepo.customEqPresetsFlow.collect { presets ->
        effectsManager.updateCustomPresets(presets)
      }
    }

    if (_hasPermission.value) {
      rescanLibrary()
    }

    viewModelScope.launch {
      libraryRepo.observeMediaStoreChanges()
        .debounce(600L)
        .collect {
          if (_hasPermission.value) {
            rescanLibrary(silent = true)
          }
        }
    }
  }

  fun requiredAudioPermission(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      android.Manifest.permission.READ_MEDIA_AUDIO
    } else {
      android.Manifest.permission.READ_EXTERNAL_STORAGE
    }
  }

  fun checkAudioPermission(): Boolean {
    val perm = requiredAudioPermission()
    return ContextCompat.checkSelfPermission(
      getApplication(),
      perm
    ) == PackageManager.PERMISSION_GRANTED
  }

  fun onPermissionResult(granted: Boolean) {
    _hasPermission.value = granted || checkAudioPermission()
    if (_hasPermission.value) {
      rescanLibrary()
    }
  }

  fun rescanLibrary(silent: Boolean = false, notifyUser: Boolean = false) {
    if (!checkAudioPermission()) {
      _hasPermission.value = false
      return
    }
    _hasPermission.value = true
    viewModelScope.launch {
      if (!silent) _isScanning.value = true
      val scanned = libraryRepo.scanDeviceAudio()
      _rawTracks.value = scanned
      playbackController.updateLibraryCatalog(scanned)
      _isScanning.value = false
      if (notifyUser) {
        _statusEvent.value = UiStatusEvent.ScanComplete(scanned.size)
      }
    }
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSortOrder(order: SortOrder) {
    _sortOrder.value = order
  }

  fun playTrackFromList(tracks: List<AudioTrack>, index: Int) {
    playbackController.playTracks(tracks, index)
  }

  fun shuffleAndPlay(tracks: List<AudioTrack>) {
    if (tracks.isEmpty()) return
    val shuffled = tracks.shuffled()
    playbackController.playTracks(shuffled, 0)
  }

  fun toggleFavorite(audioId: Long) {
    val isFav = favoriteIds.value.contains(audioId)
    viewModelScope.launch {
      libraryRepo.toggleFavorite(audioId, isFav)
    }
  }

  fun createPlaylist(name: String) {
    viewModelScope.launch {
      libraryRepo.createPlaylist(name)
    }
  }

  fun createPlaylistAndAddTrack(name: String, audioId: Long) {
    viewModelScope.launch {
      val newId = libraryRepo.createPlaylist(name)
      if (newId > 0L) {
        libraryRepo.addTrackToPlaylist(newId, audioId)
      }
    }
  }

  fun renamePlaylist(playlistId: Long, newName: String) {
    viewModelScope.launch {
      libraryRepo.renamePlaylist(playlistId, newName)
    }
  }

  fun deletePlaylist(playlistId: Long) {
    viewModelScope.launch {
      libraryRepo.deletePlaylist(playlistId)
    }
  }

  fun addTrackToPlaylist(playlistId: Long, audioId: Long) {
    viewModelScope.launch {
      libraryRepo.addTrackToPlaylist(playlistId, audioId)
    }
  }

  fun removeTrackFromPlaylist(playlistId: Long, audioId: Long) {
    viewModelScope.launch {
      libraryRepo.removeTrackFromPlaylist(playlistId, audioId)
    }
  }

  fun movePlaylistTrack(playlistId: Long, currentTrackIds: List<Long>, fromIndex: Int, toIndex: Int) {
    if (fromIndex !in currentTrackIds.indices || toIndex !in currentTrackIds.indices) return
    val mutable = currentTrackIds.toMutableList()
    val item = mutable.removeAt(fromIndex)
    mutable.add(toIndex, item)
    viewModelScope.launch {
      libraryRepo.reorderPlaylistTracks(playlistId, mutable)
    }
  }

  // Equalizer actions + persistence
  fun setEqEnabled(enabled: Boolean) {
    effectsManager.setEnabled(enabled)
    persistEq()
  }

  fun setEqBandLevel(bandIndex: Int, levelMb: Int) {
    effectsManager.setBandLevel(bandIndex, levelMb)
    persistEq()
  }

  fun applyEqPreset(preset: EqualizerPreset) {
    effectsManager.applyPreset(preset)
    persistEq()
  }

  fun setBassBoostEnabled(enabled: Boolean) {
    effectsManager.setBassBoostEnabled(enabled)
    persistEq()
  }

  fun setBassBoostStrength(strength: Int) {
    effectsManager.setBassBoostStrength(strength)
    persistEq()
  }

  fun saveCustomEqPreset(name: String) {
    val current = effectsManager.state.value
    viewModelScope.launch {
      libraryRepo.saveCustomEqPreset(name, current.bandLevelsMb, current.bassBoostStrength)
      effectsManager.applyPreset(
        EqualizerPreset(
          name = name.trim(),
          bandLevelsMb = current.bandLevelsMb,
          bassStrength = current.bassBoostStrength
        )
      )
      persistEq()
    }
  }

  fun deleteCustomEqPreset(id: Long) {
    viewModelScope.launch {
      libraryRepo.deleteCustomEqPreset(id)
    }
  }

  private fun persistEq() {
    val eq = effectsManager.state.value
    viewModelScope.launch {
      prefsRepo.saveEqualizerSettings(
        enabled = eq.isEnabled,
        presetName = eq.activePresetName,
        bandLevelsMb = eq.bandLevelsMb,
        bassEnabled = eq.bassBoostEnabled,
        bassStrength = eq.bassBoostStrength
      )
    }
  }

  // Sleep Timer
  fun startSleepTimer(minutes: Int) {
    sleepTimerManager.startTimer(minutes) {
      playbackController.pause()
    }
    _statusEvent.value = UiStatusEvent.TimerStarted(minutes)
  }

  fun cancelSleepTimer() {
    sleepTimerManager.cancelTimer()
  }

  // Preferences
  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.setLanguage(language) }
  }

  fun setSeekIntervalSeconds(seconds: Int) {
    viewModelScope.launch { prefsRepo.setSeekIntervalSeconds(seconds) }
  }

  fun clearStatusEvent() {
    _statusEvent.value = null
  }
}
