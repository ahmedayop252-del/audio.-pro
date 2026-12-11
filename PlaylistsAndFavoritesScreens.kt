package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlaylistWithTrackIds
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.AudioProTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TrackItemRow
import com.example.ui.i18n.LocalStrings

@Composable
fun PlaylistsScreen(
  playlists: List<PlaylistWithTrackIds>,
  onCreatePlaylist: (String) -> Unit,
  onRenamePlaylist: (Long, String) -> Unit,
  onDeletePlaylist: (Long) -> Unit,
  onOpenPlaylist: (Long) -> Unit,
  onBack: (() -> Unit)? = null
) {
  val strings = LocalStrings.current
  var showCreateDialog by remember { mutableStateOf(false) }
  var playlistToRename by remember { mutableStateOf<PlaylistWithTrackIds?>(null) }
  var playlistToDelete by remember { mutableStateOf<PlaylistWithTrackIds?>(null) }

  Scaffold(
    topBar = {
      AudioProTopBar(
        title = strings.playlists,
        onBack = onBack,
        actions = {
          IconButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier.testTag("playlists_top_add_button")
          ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.createPlaylist)
          }
        }
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("playlists_fab_create")
      ) {
        Icon(Icons.Rounded.Add, contentDescription = strings.createPlaylist)
      }
    },
    containerColor = MaterialTheme.colorScheme.background
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("playlists_screen")
    ) {
      if (playlists.isEmpty()) {
        EmptyStateView(
          icon = Icons.AutoMirrored.Rounded.QueueMusic,
          title = strings.noPlaylistsTitle,
          subtitle = strings.noPlaylistsSubtitle,
          actionLabel = strings.createPlaylist,
          onAction = { showCreateDialog = true }
        )
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(playlists, key = { it.id }) { playlist ->
            var menuOpen by remember { mutableStateOf(false) }
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onOpenPlaylist(playlist.id) }
                .testTag("playlist_card_${playlist.id}"),
              color = MaterialTheme.colorScheme.surfaceContainer,
              shape = RoundedCornerShape(18.dp)
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                  )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = strings.tracksCount(playlist.trackIds.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Box {
                  IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.minimumInteractiveComponentSize()
                  ) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = strings.renamePlaylist)
                  }
                  DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                      text = { Text(strings.rename) },
                      leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                      onClick = {
                        menuOpen = false
                        playlistToRename = playlist
                      }
                    )
                    DropdownMenuItem(
                      text = { Text(strings.delete) },
                      leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                      onClick = {
                        menuOpen = false
                        playlistToDelete = playlist
                      }
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    PlaylistNameDialog(
      title = strings.createPlaylist,
      initialName = "",
      onConfirm = {
        onCreatePlaylist(it)
        showCreateDialog = false
      },
      onDismiss = { showCreateDialog = false }
    )
  }

  playlistToRename?.let { target ->
    PlaylistNameDialog(
      title = strings.renamePlaylist,
      initialName = target.name,
      onConfirm = {
        onRenamePlaylist(target.id, it)
        playlistToRename = null
      },
      onDismiss = { playlistToRename = null }
    )
  }

  playlistToDelete?.let { target ->
    AlertDialog(
      onDismissRequest = { playlistToDelete = null },
      title = { Text(strings.deletePlaylist, fontWeight = FontWeight.Bold) },
      text = { Text(target.name) },
      confirmButton = {
        TextButton(
          onClick = {
            onDeletePlaylist(target.id)
            playlistToDelete = null
          }
        ) {
          Text(strings.delete, color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { playlistToDelete = null }) { Text(strings.cancel) }
      }
    )
  }
}

@Composable
fun PlaylistDetailScreen(
  playlist: PlaylistWithTrackIds?,
  allTracks: List<AudioTrack>,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  onBack: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onShuffleTracks: (List<AudioTrack>) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddTrack: (Long, Long) -> Unit,
  onRemoveTrack: (Long, Long) -> Unit,
  onMoveTrack: (Long, List<Long>, Int, Int) -> Unit
) {
  val strings = LocalStrings.current
  var showAddSongsDialog by remember { mutableStateOf(false) }

  if (playlist == null) {
    Column(modifier = Modifier.fillMaxSize()) {
      AudioProTopBar(title = strings.playlists, onBack = onBack)
      EmptyStateView(
        icon = Icons.AutoMirrored.Rounded.QueueMusic,
        title = strings.noPlaylistsTitle,
        subtitle = strings.noPlaylistsSubtitle
      )
    }
    return
  }

  val trackById = remember(allTracks) { allTracks.associateBy { it.id } }
  val playlistTracks = remember(playlist.trackIds, trackById) {
    playlist.trackIds.mapNotNull { trackById[it] }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("playlist_detail_screen")
  ) {
    AudioProTopBar(
      title = playlist.name,
      onBack = onBack,
      actions = {
        IconButton(
          onClick = { showAddSongsDialog = true },
          modifier = Modifier.testTag("playlist_detail_add_songs")
        ) {
          Icon(Icons.Rounded.Add, contentDescription = strings.addSongs)
        }
      }
    )

    if (playlistTracks.isEmpty()) {
      EmptyStateView(
        icon = Icons.AutoMirrored.Rounded.QueueMusic,
        title = playlist.name,
        subtitle = strings.noAudioSubtitle,
        actionLabel = strings.addSongs,
        onAction = { showAddSongsDialog = true }
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = { onPlayTrack(playlistTracks, 0) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp)
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(strings.playAll)
            }
            OutlinedButton(
              onClick = { onShuffleTracks(playlistTracks) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp)
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(strings.shuffleAll)
            }
          }
        }

        itemsIndexed(playlistTracks, key = { _, track -> track.id }) { index, track ->
          TrackItemRow(
            track = track,
            isPlaying = playbackState.isPlaying,
            isCurrentTrack = playbackState.currentTrack?.id == track.id,
            isFavorite = favoriteIds.contains(track.id),
            onClick = { onPlayTrack(playlistTracks, index) },
            onToggleFavorite = { onToggleFavorite(track.id) },
            onAddToPlaylist = { showAddSongsDialog = true },
            extraMenuContent = { dismiss ->
              if (index > 0) {
                DropdownMenuItem(
                  text = { Text(strings.moveUp) },
                  leadingIcon = { Icon(Icons.Rounded.ArrowUpward, contentDescription = null) },
                  onClick = {
                    dismiss()
                    onMoveTrack(playlist.id, playlist.trackIds, index, index - 1)
                  }
                )
              }
              if (index < playlistTracks.lastIndex) {
                DropdownMenuItem(
                  text = { Text(strings.moveDown) },
                  leadingIcon = { Icon(Icons.Rounded.ArrowDownward, contentDescription = null) },
                  onClick = {
                    dismiss()
                    onMoveTrack(playlist.id, playlist.trackIds, index, index + 1)
                  }
                )
              }
              DropdownMenuItem(
                text = { Text(strings.removeFromPlaylist) },
                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                onClick = {
                  dismiss()
                  onRemoveTrack(playlist.id, track.id)
                }
              )
            }
          )
        }
      }
    }
  }

  if (showAddSongsDialog) {
    val existingIds = playlist.trackIds.toSet()
    val candidates = allTracks.filterNot { existingIds.contains(it.id) }
    AlertDialog(
      onDismissRequest = { showAddSongsDialog = false },
      title = { Text(strings.addSongs, fontWeight = FontWeight.Bold) },
      text = {
        if (candidates.isEmpty()) {
          Text(strings.noAudioFound)
        } else {
          LazyColumn(modifier = Modifier.height(300.dp)) {
            items(candidates, key = { it.id }) { track ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onAddTrack(playlist.id, track.id) }
                  .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                AlbumArtwork(
                  artworkUri = track.albumArtUri,
                  contentDescription = track.title,
                  size = 40.dp,
                  cornerRadius = 10.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(track.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Icon(Icons.Rounded.Add, contentDescription = strings.addSongs, tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showAddSongsDialog = false }) { Text(strings.close) }
      }
    )
  }
}

@Composable
fun FavoritesScreen(
  favoriteTracks: List<AudioTrack>,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  onBack: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onShuffleTracks: (List<AudioTrack>) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylistRequest: (AudioTrack) -> Unit
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().testTag("favorites_screen")) {
    AudioProTopBar(title = strings.favorites, onBack = onBack)
    if (favoriteTracks.isEmpty()) {
      EmptyStateView(
        icon = Icons.Rounded.Favorite,
        title = strings.noFavoritesTitle,
        subtitle = strings.noFavoritesSubtitle
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = { onPlayTrack(favoriteTracks, 0) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp)
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(strings.playAll)
            }
            OutlinedButton(
              onClick = { onShuffleTracks(favoriteTracks) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp)
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(strings.shuffleAll)
            }
          }
        }
        itemsIndexed(favoriteTracks, key = { _, track -> track.id }) { idx, track ->
          TrackItemRow(
            track = track,
            isPlaying = playbackState.isPlaying,
            isCurrentTrack = playbackState.currentTrack?.id == track.id,
            isFavorite = favoriteIds.contains(track.id),
            onClick = { onPlayTrack(favoriteTracks, idx) },
            onToggleFavorite = { onToggleFavorite(track.id) },
            onAddToPlaylist = { onAddToPlaylistRequest(track) }
          )
        }
      }
    }
  }
}

@Composable
private fun PlaylistNameDialog(
  title: String,
  initialName: String,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var name by remember { mutableStateOf(initialName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, fontWeight = FontWeight.Bold) },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        placeholder = { Text(strings.playlistNameHint) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("playlist_name_input")
      )
    },
    confirmButton = {
      TextButton(
        onClick = {
          if (name.isNotBlank()) onConfirm(name.trim())
        },
        enabled = name.isNotBlank(),
        modifier = Modifier.testTag("playlist_dialog_save")
      ) {
        Text(strings.save)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    }
  )
}
