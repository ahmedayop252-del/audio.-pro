package com.example.data.repository

import com.example.data.local.AudioProDao
import com.example.data.local.CustomEqPresetEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.PlaylistWithTrackIds
import com.example.data.mediastore.MediaStoreAudioScanner
import com.example.model.AudioTrack
import com.example.model.EqualizerPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class AudioLibraryRepository(
  private val scanner: MediaStoreAudioScanner,
  private val dao: AudioProDao
) {
  suspend fun scanDeviceAudio(): List<AudioTrack> = scanner.scanDeviceAudio()

  fun observeMediaStoreChanges(): Flow<Unit> = scanner.observeAudioStoreChanges()

  val favoriteIdsFlow: Flow<Set<Long>> = dao.observeFavoriteIds().map { it.toSet() }

  val playlistsFlow: Flow<List<PlaylistWithTrackIds>> = combine(
    dao.observePlaylists(),
    dao.observeAllPlaylistTracks()
  ) { playlists, allLinks ->
    val grouped = allLinks.groupBy { it.playlistId }
    playlists.map { playlist ->
      val trackIds = grouped[playlist.id]
        ?.sortedBy { it.sortOrder }
        ?.map { it.audioId }
        ?: emptyList()
      PlaylistWithTrackIds(
        id = playlist.id,
        name = playlist.name,
        createdAt = playlist.createdAt,
        trackIds = trackIds
      )
    }
  }

  val customEqPresetsFlow: Flow<List<EqualizerPreset>> = dao.observeCustomEqPresets().map { list ->
    list.map { entity ->
      EqualizerPreset(
        id = entity.id,
        name = entity.name,
        bandLevelsMb = entity.bandLevelsCsv.split(",").mapNotNull { it.trim().toIntOrNull() },
        bassStrength = entity.bassStrength,
        isBuiltIn = false
      )
    }
  }

  suspend fun toggleFavorite(audioId: Long, currentlyFavorite: Boolean) {
    if (currentlyFavorite) {
      dao.deleteFavorite(audioId)
    } else {
      dao.insertFavorite(FavoriteEntity(audioId = audioId))
    }
  }

  suspend fun createPlaylist(name: String): Long {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return -1L
    return dao.insertPlaylist(PlaylistEntity(name = cleanName))
  }

  suspend fun renamePlaylist(playlistId: Long, newName: String) {
    val cleanName = newName.trim()
    if (cleanName.isNotEmpty()) {
      dao.renamePlaylist(playlistId, cleanName)
    }
  }

  suspend fun deletePlaylist(playlistId: Long) {
    dao.deletePlaylist(playlistId)
  }

  suspend fun addTrackToPlaylist(playlistId: Long, audioId: Long) {
    val nextOrder = dao.getMaxSortOrder(playlistId) + 1
    dao.insertPlaylistTrack(
      PlaylistTrackEntity(
        playlistId = playlistId,
        audioId = audioId,
        sortOrder = nextOrder
      )
    )
  }

  suspend fun removeTrackFromPlaylist(playlistId: Long, audioId: Long) {
    dao.removeTrackFromPlaylist(playlistId, audioId)
  }

  suspend fun reorderPlaylistTracks(playlistId: Long, orderedAudioIds: List<Long>) {
    dao.reorderPlaylistTracks(playlistId, orderedAudioIds)
  }

  suspend fun saveCustomEqPreset(name: String, bandLevelsMb: List<Int>, bassStrength: Int) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    dao.insertCustomEqPreset(
      CustomEqPresetEntity(
        name = cleanName,
        bandLevelsCsv = bandLevelsMb.joinToString(","),
        bassStrength = bassStrength
      )
    )
  }

  suspend fun deleteCustomEqPreset(id: Long) {
    dao.deleteCustomEqPreset(id)
  }
}
