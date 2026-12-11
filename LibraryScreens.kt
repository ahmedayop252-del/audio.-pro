package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.AlbumGroup
import com.example.model.ArtistGroup
import com.example.model.AudioTrack
import com.example.model.FolderGroup
import com.example.model.PlaybackUiState
import com.example.model.SortOrder
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.AudioProTopBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PermissionRequestCard
import com.example.ui.components.TrackItemRow
import com.example.ui.i18n.LocalStrings
import com.example.ui.viewmodel.LibraryState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
  libraryState: LibraryState,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  onRequestPermission: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSortOrderChange: (SortOrder) -> Unit,
  onRescan: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onShuffleTracks: (List<AudioTrack>) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylistRequest: (AudioTrack) -> Unit,
  onOpenAlbum: (Long) -> Unit,
  onOpenArtist: (String) -> Unit,
  onOpenFolder: (String) -> Unit
) {
  val strings = LocalStrings.current
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf(strings.allSongs, strings.albums, strings.artists, strings.folders)

  if (!libraryState.hasAudioPermission) {
    PermissionRequestCard(onRequestPermission = onRequestPermission)
    return
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("library_screen")
  ) {
    AudioProTopBar(
      title = strings.library,
      actions = {
        IconButton(onClick = onRescan, modifier = Modifier.testTag("library_rescan_button")) {
          Icon(Icons.Rounded.Refresh, contentDescription = strings.rescanLibrary)
        }
      }
    )

    SecondaryTabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.background,
      contentColor = MaterialTheme.colorScheme.primary
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = {
            Text(
              text = title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
            )
          },
          modifier = Modifier.testTag("library_tab_$index")
        )
      }
    }

    when (selectedTab) {
      0 -> SongsListBody(
        tracks = libraryState.tracks,
        searchQuery = libraryState.searchQuery,
        sortOrder = libraryState.sortOrder,
        favoriteIds = favoriteIds,
        playbackState = playbackState,
        onSearchQueryChange = onSearchQueryChange,
        onSortOrderChange = onSortOrderChange,
        onRescan = onRescan,
        onPlayTrack = onPlayTrack,
        onShuffleTracks = onShuffleTracks,
        onToggleFavorite = onToggleFavorite,
        onAddToPlaylistRequest = onAddToPlaylistRequest
      )
      1 -> AlbumsGridBody(
        albums = libraryState.albums,
        onOpenAlbum = onOpenAlbum,
        onRescan = onRescan
      )
      2 -> ArtistsListBody(
        artists = libraryState.artists,
        onOpenArtist = onOpenArtist,
        onRescan = onRescan
      )
      3 -> FoldersListBody(
        folders = libraryState.folders,
        onOpenFolder = onOpenFolder,
        onRescan = onRescan
      )
    }
  }
}

@Composable
fun AllSongsScreen(
  libraryState: LibraryState,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  onBack: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSortOrderChange: (SortOrder) -> Unit,
  onRescan: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onShuffleTracks: (List<AudioTrack>) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylistRequest: (AudioTrack) -> Unit
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().testTag("all_songs_screen")) {
    AudioProTopBar(
      title = strings.allSongs,
      onBack = onBack,
      actions = {
        IconButton(onClick = onRescan) {
          Icon(Icons.Rounded.Refresh, contentDescription = strings.rescanLibrary)
        }
      }
    )
    SongsListBody(
      tracks = libraryState.tracks,
      searchQuery = libraryState.searchQuery,
      sortOrder = libraryState.sortOrder,
      favoriteIds = favoriteIds,
      playbackState = playbackState,
      onSearchQueryChange = onSearchQueryChange,
      onSortOrderChange = onSortOrderChange,
      onRescan = onRescan,
      onPlayTrack = onPlayTrack,
      onShuffleTracks = onShuffleTracks,
      onToggleFavorite = onToggleFavorite,
      onAddToPlaylistRequest = onAddToPlaylistRequest
    )
  }
}

@Composable
private fun SongsListBody(
  tracks: List<AudioTrack>,
  searchQuery: String,
  sortOrder: SortOrder,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  onSearchQueryChange: (String) -> Unit,
  onSortOrderChange: (SortOrder) -> Unit,
  onRescan: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onShuffleTracks: (List<AudioTrack>) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylistRequest: (AudioTrack) -> Unit
) {
  val strings = LocalStrings.current
  var sortMenuOpen by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = strings.close)
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .weight(1f)
          .testTag("songs_search_input")
      )

      Box {
        IconButton(
          onClick = { sortMenuOpen = true },
          modifier = Modifier.testTag("songs_sort_button")
        ) {
          Icon(Icons.Rounded.SwapVert, contentDescription = strings.sortByTitle)
        }
        DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
          DropdownMenuItem(
            text = { Text(strings.sortByTitle) },
            onClick = { sortMenuOpen = false; onSortOrderChange(SortOrder.TITLE) }
          )
          DropdownMenuItem(
            text = { Text(strings.sortByRecent) },
            onClick = { sortMenuOpen = false; onSortOrderChange(SortOrder.DATE_ADDED) }
          )
          DropdownMenuItem(
            text = { Text(strings.sortByDuration) },
            onClick = { sortMenuOpen = false; onSortOrderChange(SortOrder.DURATION) }
          )
          DropdownMenuItem(
            text = { Text(strings.sortByArtist) },
            onClick = { sortMenuOpen = false; onSortOrderChange(SortOrder.ARTIST) }
          )
        }
      }
    }

    if (tracks.isEmpty()) {
      EmptyStateView(
        icon = Icons.Rounded.MusicNote,
        title = if (searchQuery.isNotBlank()) strings.noSearchResults else strings.noAudioFound,
        subtitle = if (searchQuery.isNotBlank()) searchQuery else strings.noAudioSubtitle,
        actionLabel = if (searchQuery.isBlank()) strings.rescanLibrary else null,
        onAction = if (searchQuery.isBlank()) onRescan else null
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Button(
              onClick = { onPlayTrack(tracks, 0) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("play_all_button")
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(strings.playAll)
            }
            OutlinedButton(
              onClick = { onShuffleTracks(tracks) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("shuffle_all_button")
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(strings.shuffleAll)
            }
          }
        }
        items(tracks, key = { it.id }) { track ->
          val index = tracks.indexOf(track)
          TrackItemRow(
            track = track,
            isPlaying = playbackState.isPlaying,
            isCurrentTrack = playbackState.currentTrack?.id == track.id,
            isFavorite = favoriteIds.contains(track.id),
            onClick = { onPlayTrack(tracks, index) },
            onToggleFavorite = { onToggleFavorite(track.id) },
            onAddToPlaylist = { onAddToPlaylistRequest(track) }
          )
        }
      }
    }
  }
}

@Composable
fun AlbumsScreen(
  albums: List<AlbumGroup>,
  onBack: () -> Unit,
  onOpenAlbum: (Long) -> Unit,
  onRescan: () -> Unit
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().testTag("albums_screen")) {
    AudioProTopBar(title = strings.albums, onBack = onBack)
    AlbumsGridBody(albums = albums, onOpenAlbum = onOpenAlbum, onRescan = onRescan)
  }
}

@Composable
private fun AlbumsGridBody(
  albums: List<AlbumGroup>,
  onOpenAlbum: (Long) -> Unit,
  onRescan: () -> Unit
) {
  val strings = LocalStrings.current
  if (albums.isEmpty()) {
    EmptyStateView(
      icon = Icons.Rounded.Album,
      title = strings.noAudioFound,
      subtitle = strings.noAudioSubtitle,
      actionLabel = strings.rescanLibrary,
      onAction = onRescan
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val columns = if (maxWidth > 620.dp) 3 else 2
    val rows = albums.chunked(columns)
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      items(rows) { rowAlbums ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          rowAlbums.forEach { album ->
            Surface(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .clickable { onOpenAlbum(album.albumId) }
                .testTag("album_card_${album.albumId}"),
              color = MaterialTheme.colorScheme.surfaceContainer,
              shape = RoundedCornerShape(18.dp)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                AlbumArtwork(
                  artworkUri = album.artworkUri,
                  contentDescription = album.name,
                  size = 136.dp,
                  cornerRadius = 14.dp,
                  iconSize = 44.dp,
                  modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(
                  text = album.name,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${album.artist} • ${strings.songsCount(album.tracks.size)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
          repeat(columns - rowAlbums.size) {
            Spacer(Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
fun ArtistsScreen(
  artists: List<ArtistGroup>,
  onBack: () -> Unit,
  onOpenArtist: (String) -> Unit,
  onRescan: () -> Unit
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().testTag("artists_screen")) {
    AudioProTopBar(title = strings.artists, onBack = onBack)
    ArtistsListBody(artists = artists, onOpenArtist = onOpenArtist, onRescan = onRescan)
  }
}

@Composable
private fun ArtistsListBody(
  artists: List<ArtistGroup>,
  onOpenArtist: (String) -> Unit,
  onRescan: () -> Unit
) {
  val strings = LocalStrings.current
  if (artists.isEmpty()) {
    EmptyStateView(
      icon = Icons.Rounded.GraphicEq,
      title = strings.noAudioFound,
      subtitle = strings.noAudioSubtitle,
      actionLabel = strings.rescanLibrary,
      onAction = onRescan
    )
    return
  }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    items(artists, key = { it.name }) { artist ->
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onOpenArtist(artist.name) }
          .testTag("artist_row_${artist.name}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp)
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.GraphicEq,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary
            )
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = artist.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${strings.albumsCount(artist.albumCount)} • ${strings.songsCount(artist.tracks.size)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
fun FoldersScreen(
  folders: List<FolderGroup>,
  onBack: () -> Unit,
  onOpenFolder: (String) -> Unit,
  onRescan: () -> Unit
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().testTag("folders_screen")) {
    AudioProTopBar(title = strings.folders, onBack = onBack)
    FoldersListBody(folders = folders, onOpenFolder = onOpenFolder, onRescan = onRescan)
  }
}

@Composable
private fun FoldersListBody(
  folders: List<FolderGroup>,
  onOpenFolder: (String) -> Unit,
  onRescan: () -> Unit
) {
  val strings = LocalStrings.current
  if (folders.isEmpty()) {
    EmptyStateView(
      icon = Icons.Rounded.Folder,
      title = strings.noAudioFound,
      subtitle = strings.noAudioSubtitle,
      actionLabel = strings.rescanLibrary,
      onAction = onRescan
    )
    return
  }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    items(folders, key = { it.path }) { folder ->
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onOpenFolder(folder.path) }
          .testTag("folder_row_${folder.name}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp)
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Folder,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary
            )
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = folder.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${strings.songsCount(folder.tracks.size)} • ${folder.path}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}

@Composable
fun TrackCollectionDetailScreen(
  title: String,
  subtitle: String,
  tracks: List<AudioTrack>,
  favoriteIds: Set<Long>,
  playbackState: PlaybackUiState,
  onBack: () -> Unit,
  onPlayTrack: (List<AudioTrack>, Int) -> Unit,
  onShuffleTracks: (List<AudioTrack>) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylistRequest: (AudioTrack) -> Unit
) {
  val strings = LocalStrings.current
  Column(modifier = Modifier.fillMaxSize().testTag("collection_detail_screen")) {
    AudioProTopBar(title = title, onBack = onBack)
    if (tracks.isEmpty()) {
      EmptyStateView(
        icon = Icons.Rounded.LibraryMusic,
        title = strings.noAudioFound,
        subtitle = subtitle
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        item {
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = { onPlayTrack(tracks, 0) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp)
              ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.playAll)
              }
              OutlinedButton(
                onClick = { onShuffleTracks(tracks) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp)
              ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.shuffleAll)
              }
            }
          }
        }
        items(tracks, key = { it.id }) { track ->
          val index = tracks.indexOf(track)
          TrackItemRow(
            track = track,
            isPlaying = playbackState.isPlaying,
            isCurrentTrack = playbackState.currentTrack?.id == track.id,
            isFavorite = favoriteIds.contains(track.id),
            onClick = { onPlayTrack(tracks, index) },
            onToggleFavorite = { onToggleFavorite(track.id) },
            onAddToPlaylist = { onAddToPlaylistRequest(track) }
          )
        }
      }
    }
  }
}
