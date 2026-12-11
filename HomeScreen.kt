package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.model.SleepTimerState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PermissionRequestCard
import com.example.ui.components.TrackItemRow
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.TileAmberEnd
import com.example.ui.theme.TileAmberStart
import com.example.ui.theme.TileEmeraldEnd
import com.example.ui.theme.TileEmeraldStart
import com.example.ui.theme.TileOceanEnd
import com.example.ui.theme.TileOceanStart
import com.example.ui.theme.TileRoseEnd
import com.example.ui.theme.TileRoseStart
import com.example.ui.theme.TileTealEnd
import com.example.ui.theme.TileTealStart
import com.example.ui.theme.TileVioletEnd
import com.example.ui.theme.TileVioletStart
import com.example.ui.viewmodel.LibraryState

private data class HomeTileData(
  val tag: String,
  val title: String,
  val countLabel: String,
  val icon: ImageVector,
  val startColor: Color,
  val endColor: Color,
  val onClick: () -> Unit
)

@Composable
fun HomeScreen(
  libraryState: LibraryState,
  allTracks: List<AudioTrack>,
  favoritesCount: Int,
  playlistsCount: Int,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  sleepTimerState: SleepTimerState,
  onRequestPermission: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onRescan: () -> Unit,
  onShuffleAll: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylistRequest: (AudioTrack) -> Unit,
  onNavigateAllSongs: () -> Unit,
  onNavigateAlbums: () -> Unit,
  onNavigateArtists: () -> Unit,
  onNavigateFolders: () -> Unit,
  onNavigateFavorites: () -> Unit,
  onNavigatePlaylists: () -> Unit,
  onNavigateEqualizer: () -> Unit,
  onNavigateSleepTimer: () -> Unit,
  onNavigateSettings: () -> Unit
) {
  val strings = LocalStrings.current
  var showSearchBar by remember { mutableStateOf(false) }

  if (!libraryState.hasAudioPermission) {
    PermissionRequestCard(onRequestPermission = onRequestPermission)
    return
  }

  val tiles = listOf(
    HomeTileData(
      tag = "home_tile_all_songs",
      title = strings.allSongs,
      countLabel = strings.songsCount(allTracks.size),
      icon = Icons.Rounded.MusicNote,
      startColor = TileEmeraldStart,
      endColor = TileEmeraldEnd,
      onClick = onNavigateAllSongs
    ),
    HomeTileData(
      tag = "home_tile_albums",
      title = strings.albums,
      countLabel = strings.albumsCount(libraryState.albums.size),
      icon = Icons.Rounded.Album,
      startColor = TileVioletStart,
      endColor = TileVioletEnd,
      onClick = onNavigateAlbums
    ),
    HomeTileData(
      tag = "home_tile_artists",
      title = strings.artists,
      countLabel = strings.artistsCount(libraryState.artists.size),
      icon = Icons.Rounded.GraphicEq,
      startColor = TileAmberStart,
      endColor = TileAmberEnd,
      onClick = onNavigateArtists
    ),
    HomeTileData(
      tag = "home_tile_folders",
      title = strings.folders,
      countLabel = strings.foldersCount(libraryState.folders.size),
      icon = Icons.Rounded.Folder,
      startColor = TileOceanStart,
      endColor = TileOceanEnd,
      onClick = onNavigateFolders
    ),
    HomeTileData(
      tag = "home_tile_favorites",
      title = strings.favorites,
      countLabel = strings.songsCount(favoritesCount),
      icon = Icons.Rounded.Favorite,
      startColor = TileRoseStart,
      endColor = TileRoseEnd,
      onClick = onNavigateFavorites
    ),
    HomeTileData(
      tag = "home_tile_playlists",
      title = strings.playlists,
      countLabel = strings.playlistsCount(playlistsCount),
      icon = Icons.AutoMirrored.Rounded.QueueMusic,
      startColor = TileTealStart,
      endColor = TileTealEnd,
      onClick = onNavigatePlaylists
    )
  )

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("home_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_audio_pro_emblem),
          contentDescription = strings.appName,
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)) {
              append("AUDIO ")
            }
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)) {
              append("PRO")
            }
          },
          style = MaterialTheme.typography.headlineMedium,
          modifier = Modifier.weight(1f)
        )
        IconButton(
          onClick = {
            showSearchBar = !showSearchBar
            if (!showSearchBar) onSearchQueryChange("")
          },
          modifier = Modifier.testTag("home_search_toggle")
        ) {
          Icon(
            imageVector = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
            contentDescription = strings.searchHint
          )
        }
        IconButton(
          onClick = onRescan,
          modifier = Modifier.testTag("home_rescan_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = strings.rescanLibrary
          )
        }
        IconButton(
          onClick = onNavigateSettings,
          modifier = Modifier.testTag("home_settings_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = strings.settings
          )
        }
      }
    }

    item {
      AnimatedVisibility(visible = showSearchBar || libraryState.searchQuery.isNotEmpty()) {
        OutlinedTextField(
          value = libraryState.searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = { Text(strings.searchHint) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (libraryState.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChange("") }) {
                Icon(Icons.Rounded.Close, contentDescription = strings.close)
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_search_input")
        )
      }
    }

    if (libraryState.isScanning) {
      item {
        Column(modifier = Modifier.fillMaxWidth()) {
          LinearProgressIndicator(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = strings.rescanning,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    if (libraryState.searchQuery.isNotBlank()) {
      if (libraryState.tracks.isEmpty()) {
        item {
          EmptyStateView(
            icon = Icons.Rounded.Search,
            title = strings.noSearchResults,
            subtitle = libraryState.searchQuery
          )
        }
      } else {
        items(libraryState.tracks, key = { it.id }) { track ->
          val idx = libraryState.tracks.indexOf(track)
          TrackItemRow(
            track = track,
            isPlaying = playbackState.isPlaying,
            isCurrentTrack = playbackState.currentTrack?.id == track.id,
            isFavorite = favoriteIds.contains(track.id),
            onClick = { onPlayTrack(libraryState.tracks, idx) },
            onToggleFavorite = { onToggleFavorite(track.id) },
            onAddToPlaylist = { onAddToPlaylistRequest(track) }
          )
        }
      }
      return@LazyColumn
    }

    // Quick Action Filter Chips Row
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        item {
          FilterChip(
            selected = true,
            onClick = onNavigateAllSongs,
            label = { Text(strings.allFilter) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            )
          )
        }
        item {
          AssistChip(
            onClick = onShuffleAll,
            enabled = allTracks.isNotEmpty(),
            label = { Text(strings.shuffleAll) },
            leadingIcon = { Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp)) },
            colors = AssistChipDefaults.assistChipColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            modifier = Modifier.testTag("home_shuffle_chip")
          )
        }
        item {
          AssistChip(
            onClick = onNavigateEqualizer,
            label = { Text(strings.equalizer) },
            leadingIcon = { Icon(Icons.Rounded.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp)) },
            modifier = Modifier.testTag("home_eq_chip")
          )
        }
        item {
          AssistChip(
            onClick = onNavigateSleepTimer,
            label = {
              Text(
                if (sleepTimerState.isActive) {
                  val mins = (sleepTimerState.remainingMillis / 60_000L).toInt() + 1
                  "${strings.sleepTimer} (${mins}m)"
                } else {
                  strings.sleepTimer
                }
              )
            },
            leadingIcon = {
              Icon(
                Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = if (sleepTimerState.isActive) EmeraldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
            },
            modifier = Modifier.testTag("home_timer_chip")
          )
        }
      }
    }

    // 2x3 or 3x2 Responsive Category Grid
    item {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth > 620.dp) 3 else 2
        val rows = tiles.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          rows.forEach { rowTiles ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              rowTiles.forEach { tile ->
                HomeCategoryTile(
                  tile = tile,
                  modifier = Modifier.weight(1f)
                )
              }
              repeat(columns - rowTiles.size) {
                Spacer(Modifier.weight(1f))
              }
            }
          }
        }
      }
    }

    // Recently Added Section
    if (allTracks.isEmpty() && !libraryState.isScanning) {
      item {
        EmptyStateView(
          icon = Icons.Rounded.LibraryMusic,
          title = strings.noAudioFound,
          subtitle = strings.noAudioSubtitle,
          actionLabel = strings.rescanLibrary,
          onAction = onRescan
        )
      }
    } else if (allTracks.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = strings.recentlyAdded,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = strings.songsCount(allTracks.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onNavigateAllSongs)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      val recentTracks = allTracks.take(8)
      items(recentTracks, key = { it.id }) { track ->
        val idx = recentTracks.indexOf(track)
        TrackItemRow(
          track = track,
          isPlaying = playbackState.isPlaying,
          isCurrentTrack = playbackState.currentTrack?.id == track.id,
          isFavorite = favoriteIds.contains(track.id),
          onClick = { onPlayTrack(recentTracks, idx) },
          onToggleFavorite = { onToggleFavorite(track.id) },
          onAddToPlaylist = { onAddToPlaylistRequest(track) }
        )
      }
    }
  }
}

@Composable
private fun HomeCategoryTile(
  tile: HomeTileData,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .height(126.dp)
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = tile.onClick)
      .testTag(tile.tag),
    shape = RoundedCornerShape(22.dp),
    tonalElevation = 4.dp
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.linearGradient(
            colors = listOf(tile.startColor, tile.endColor)
          )
        )
        .padding(16.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = tile.icon,
            contentDescription = tile.title,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
          )
        }
        Column {
          Text(
            text = tile.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = tile.countLabel,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.86f),
            maxLines = 1
          )
        }
      }
    }
  }
}
