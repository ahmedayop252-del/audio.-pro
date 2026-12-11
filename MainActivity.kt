package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.AppLanguage
import com.example.model.AudioTrack
import com.example.playback.PlaybackService
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.AudioProRoutes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.AllSongsScreen
import com.example.ui.screens.ArtistsScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepTimerScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TrackCollectionDetailScreen
import com.example.ui.theme.AudioProTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiStatusEvent

class MainActivity : ComponentActivity() {
  private var openNowPlayingOnStart by mutableStateOf(false)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    openNowPlayingOnStart = intent?.getBooleanExtra(PlaybackService.EXTRA_OPEN_NOW_PLAYING, false) == true
    setContent {
      AudioProRoot(
        openNowPlayingTrigger = openNowPlayingOnStart,
        onNowPlayingHandled = { openNowPlayingOnStart = false }
      )
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    if (intent.getBooleanExtra(PlaybackService.EXTRA_OPEN_NOW_PLAYING, false)) {
      openNowPlayingOnStart = true
    }
  }
}

@Composable
fun AudioProRoot(
  openNowPlayingTrigger: Boolean = false,
  onNowPlayingHandled: () -> Unit = {},
  viewModel: MainViewModel = viewModel()
) {
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
  val allTracks by viewModel.allTracksUnfiltered.collectAsStateWithLifecycle()
  val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
  val eqState by viewModel.equalizerState.collectAsStateWithLifecycle()
  val sleepTimerState by viewModel.sleepTimerState.collectAsStateWithLifecycle()
  val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
  val playlists by viewModel.playlists.collectAsStateWithLifecycle()

  val strings = remember(prefs.language) { stringsFor(prefs.language) }
  val layoutDirection = if (prefs.language == AppLanguage.ARABIC) {
    LayoutDirection.Rtl
  } else {
    LayoutDirection.Ltr
  }

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val snackbarHostState = remember { SnackbarHostState() }
  var trackForPlaylistDialog by remember { mutableStateOf<AudioTrack?>(null) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { result ->
    val audioPerm = viewModel.requiredAudioPermission()
    val granted = result[audioPerm] == true || viewModel.checkAudioPermission()
    viewModel.onPermissionResult(granted)
  }

  val requestAudioAndNotificationPermissions = {
    val permissions = mutableListOf(viewModel.requiredAudioPermission())
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      permissions.add(Manifest.permission.POST_NOTIFICATIONS)
    }
    permissionLauncher.launch(permissions.toTypedArray())
  }

  val statusEvent by viewModel.statusEvent.collectAsStateWithLifecycle()

  LaunchedEffect(playbackState.errorMessage) {
    playbackState.errorMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.playbackController.clearError()
    }
  }

  LaunchedEffect(statusEvent, strings) {
    val event = statusEvent ?: return@LaunchedEffect
    val message = when (event) {
      is UiStatusEvent.ScanComplete -> strings.scanComplete(event.count)
      is UiStatusEvent.TimerStarted -> strings.timerSetToast(event.minutes)
    }
    snackbarHostState.showSnackbar(message)
    viewModel.clearStatusEvent()
  }

  LaunchedEffect(openNowPlayingTrigger, currentRoute) {
    if (openNowPlayingTrigger && currentRoute != null && currentRoute != AudioProRoutes.SPLASH) {
      navController.navigate(AudioProRoutes.NOW_PLAYING) {
        launchSingleTop = true
      }
      onNowPlayingHandled()
    }
  }

  val showMainChrome = currentRoute in setOf(
    AudioProRoutes.HOME,
    AudioProRoutes.LIBRARY,
    AudioProRoutes.PLAYLISTS,
    AudioProRoutes.SETTINGS
  )
  val showMiniPlayer = playbackState.currentTrack != null &&
    currentRoute != AudioProRoutes.SPLASH &&
    currentRoute != AudioProRoutes.NOW_PLAYING

  CompositionLocalProvider(
    LocalStrings provides strings,
    LocalLayoutDirection provides layoutDirection
  ) {
    AudioProTheme(themeMode = prefs.themeMode, language = prefs.language) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val isSplash = currentRoute == AudioProRoutes.SPLASH
        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          snackbarHost = { SnackbarHost(snackbarHostState) },
          contentWindowInsets = if (isSplash) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
          bottomBar = {
            if (!useRail && (showMiniPlayer || showMainChrome)) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .let { if (!showMainChrome) it.navigationBarsPadding() else it }
              ) {
                if (showMiniPlayer) {
                  MiniPlayerBar(
                    playbackState = playbackState,
                    onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                    onNext = { viewModel.playbackController.seekToNext() },
                    onOpenNowPlaying = { navController.navigate(AudioProRoutes.NOW_PLAYING) }
                  )
                }
                if (showMainChrome) {
                  NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val items = listOf(
                      Triple(AudioProRoutes.HOME, strings.home, Icons.Rounded.Home),
                      Triple(AudioProRoutes.LIBRARY, strings.library, Icons.Rounded.LibraryMusic),
                      Triple(AudioProRoutes.PLAYLISTS, strings.playlists, Icons.AutoMirrored.Rounded.QueueMusic),
                      Triple(AudioProRoutes.SETTINGS, strings.settings, Icons.Rounded.Settings)
                    )
                    items.forEach { (route, label, icon) ->
                      NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = {
                          navController.navigate(route) {
                            popUpTo(AudioProRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                          }
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("nav_bar_$route")
                      )
                    }
                  }
                }
              }
            }
          }
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
          ) {
            if (useRail && showMainChrome) {
              NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                val items = listOf(
                  Triple(AudioProRoutes.HOME, strings.home, Icons.Rounded.Home),
                  Triple(AudioProRoutes.LIBRARY, strings.library, Icons.Rounded.LibraryMusic),
                  Triple(AudioProRoutes.PLAYLISTS, strings.playlists, Icons.AutoMirrored.Rounded.QueueMusic),
                  Triple(AudioProRoutes.SETTINGS, strings.settings, Icons.Rounded.Settings)
                )
                items.forEach { (route, label, icon) ->
                  NavigationRailItem(
                    selected = currentRoute == route,
                    onClick = {
                      navController.navigate(route) {
                        popUpTo(AudioProRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                      }
                    },
                    icon = { Icon(icon, contentDescription = label) },
                    label = { Text(label, maxLines = 1) }
                  )
                }
              }
            }

            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
              Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                NavHost(
                  navController = navController,
                  startDestination = AudioProRoutes.SPLASH
                ) {
                  composable(AudioProRoutes.SPLASH) {
                    SplashScreen(
                      onSplashFinished = {
                        navController.navigate(AudioProRoutes.HOME) {
                          popUpTo(AudioProRoutes.SPLASH) { inclusive = true }
                        }
                        if (!viewModel.checkAudioPermission()) {
                          requestAudioAndNotificationPermissions()
                        } else {
                          viewModel.onPermissionResult(true)
                        }
                      }
                    )
                  }

                  composable(AudioProRoutes.HOME) {
                    HomeScreen(
                      libraryState = libraryState,
                      allTracks = allTracks,
                      favoritesCount = favoriteIds.size,
                      playlistsCount = playlists.size,
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      sleepTimerState = sleepTimerState,
                      onRequestPermission = requestAudioAndNotificationPermissions,
                      onSearchQueryChange = viewModel::setSearchQuery,
                      onRescan = { viewModel.rescanLibrary(notifyUser = true) },
                      onShuffleAll = { viewModel.shuffleAndPlay(allTracks) },
                      onPlayTrack = viewModel::playTrackFromList,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it },
                      onNavigateAllSongs = { navController.navigate(AudioProRoutes.ALL_SONGS) },
                      onNavigateAlbums = { navController.navigate(AudioProRoutes.ALBUMS) },
                      onNavigateArtists = { navController.navigate(AudioProRoutes.ARTISTS) },
                      onNavigateFolders = { navController.navigate(AudioProRoutes.FOLDERS) },
                      onNavigateFavorites = { navController.navigate(AudioProRoutes.FAVORITES) },
                      onNavigatePlaylists = { navController.navigate(AudioProRoutes.PLAYLISTS) },
                      onNavigateEqualizer = { navController.navigate(AudioProRoutes.EQUALIZER) },
                      onNavigateSleepTimer = { navController.navigate(AudioProRoutes.SLEEP_TIMER) },
                      onNavigateSettings = { navController.navigate(AudioProRoutes.SETTINGS) }
                    )
                  }

                  composable(AudioProRoutes.LIBRARY) {
                    LibraryScreen(
                      libraryState = libraryState,
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onRequestPermission = requestAudioAndNotificationPermissions,
                      onSearchQueryChange = viewModel::setSearchQuery,
                      onSortOrderChange = viewModel::setSortOrder,
                      onRescan = { viewModel.rescanLibrary(notifyUser = true) },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it },
                      onOpenAlbum = { albumId -> navController.navigate(AudioProRoutes.albumDetail(albumId)) },
                      onOpenArtist = { artist -> navController.navigate(AudioProRoutes.artistDetail(artist)) },
                      onOpenFolder = { path -> navController.navigate(AudioProRoutes.folderDetail(path)) }
                    )
                  }

                  composable(AudioProRoutes.ALL_SONGS) {
                    AllSongsScreen(
                      libraryState = libraryState,
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onBack = { navController.popBackStack() },
                      onSearchQueryChange = viewModel::setSearchQuery,
                      onSortOrderChange = viewModel::setSortOrder,
                      onRescan = { viewModel.rescanLibrary(notifyUser = true) },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it }
                    )
                  }

                  composable(AudioProRoutes.ALBUMS) {
                    AlbumsScreen(
                      albums = libraryState.albums,
                      onBack = { navController.popBackStack() },
                      onOpenAlbum = { albumId -> navController.navigate(AudioProRoutes.albumDetail(albumId)) },
                      onRescan = { viewModel.rescanLibrary(notifyUser = true) }
                    )
                  }

                  composable(
                    route = AudioProRoutes.ALBUM_DETAIL,
                    arguments = listOf(navArgument("albumId") { type = NavType.LongType })
                  ) { entry ->
                    val albumId = entry.arguments?.getLong("albumId") ?: 0L
                    val album = libraryState.albums.firstOrNull { it.albumId == albumId }
                    TrackCollectionDetailScreen(
                      title = album?.name ?: strings.albums,
                      subtitle = if (album != null) "${album.artist} • ${strings.songsCount(album.tracks.size)}" else "",
                      tracks = album?.tracks ?: emptyList(),
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onBack = { navController.popBackStack() },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it }
                    )
                  }

                  composable(AudioProRoutes.ARTISTS) {
                    ArtistsScreen(
                      artists = libraryState.artists,
                      onBack = { navController.popBackStack() },
                      onOpenArtist = { artist -> navController.navigate(AudioProRoutes.artistDetail(artist)) },
                      onRescan = { viewModel.rescanLibrary(notifyUser = true) }
                    )
                  }

                  composable(
                    route = AudioProRoutes.ARTIST_DETAIL,
                    arguments = listOf(navArgument("artistName") { type = NavType.StringType })
                  ) { entry ->
                    val artistName = Uri.decode(entry.arguments?.getString("artistName") ?: "")
                    val artist = libraryState.artists.firstOrNull { it.name == artistName }
                    TrackCollectionDetailScreen(
                      title = artist?.name ?: strings.artists,
                      subtitle = if (artist != null) strings.songsCount(artist.tracks.size) else "",
                      tracks = artist?.tracks ?: emptyList(),
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onBack = { navController.popBackStack() },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it }
                    )
                  }

                  composable(AudioProRoutes.FOLDERS) {
                    FoldersScreen(
                      folders = libraryState.folders,
                      onBack = { navController.popBackStack() },
                      onOpenFolder = { path -> navController.navigate(AudioProRoutes.folderDetail(path)) },
                      onRescan = { viewModel.rescanLibrary(notifyUser = true) }
                    )
                  }

                  composable(
                    route = AudioProRoutes.FOLDER_DETAIL,
                    arguments = listOf(navArgument("folderPath") { type = NavType.StringType })
                  ) { entry ->
                    val folderPath = Uri.decode(entry.arguments?.getString("folderPath") ?: "")
                    val folder = libraryState.folders.firstOrNull { it.path == folderPath }
                    TrackCollectionDetailScreen(
                      title = folder?.name ?: strings.folders,
                      subtitle = folder?.path ?: "",
                      tracks = folder?.tracks ?: emptyList(),
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onBack = { navController.popBackStack() },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it }
                    )
                  }

                  composable(AudioProRoutes.PLAYLISTS) {
                    PlaylistsScreen(
                      playlists = playlists,
                      onCreatePlaylist = viewModel::createPlaylist,
                      onRenamePlaylist = viewModel::renamePlaylist,
                      onDeletePlaylist = viewModel::deletePlaylist,
                      onOpenPlaylist = { pid -> navController.navigate(AudioProRoutes.playlistDetail(pid)) }
                    )
                  }

                  composable(
                    route = AudioProRoutes.PLAYLIST_DETAIL,
                    arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
                  ) { entry ->
                    val pid = entry.arguments?.getLong("playlistId") ?: -1L
                    val playlist = playlists.firstOrNull { it.id == pid }
                    PlaylistDetailScreen(
                      playlist = playlist,
                      allTracks = allTracks,
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onBack = { navController.popBackStack() },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddTrack = viewModel::addTrackToPlaylist,
                      onRemoveTrack = viewModel::removeTrackFromPlaylist,
                      onMoveTrack = viewModel::movePlaylistTrack
                    )
                  }

                  composable(AudioProRoutes.FAVORITES) {
                    val favTracks = remember(allTracks, favoriteIds) {
                      allTracks.filter { favoriteIds.contains(it.id) }
                    }
                    FavoritesScreen(
                      favoriteTracks = favTracks,
                      favoriteIds = favoriteIds,
                      playbackState = playbackState,
                      onBack = { navController.popBackStack() },
                      onPlayTrack = viewModel::playTrackFromList,
                      onShuffleTracks = viewModel::shuffleAndPlay,
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylistRequest = { trackForPlaylistDialog = it }
                    )
                  }

                  composable(AudioProRoutes.NOW_PLAYING) {
                    val currentId = playbackState.currentTrack?.id
                    NowPlayingScreen(
                      playbackState = playbackState,
                      isFavorite = currentId != null && favoriteIds.contains(currentId),
                      seekIntervalSeconds = prefs.seekIntervalSeconds,
                      onBack = { navController.popBackStack() },
                      onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                      onPrevious = { viewModel.playbackController.seekToPrevious() },
                      onNext = { viewModel.playbackController.seekToNext() },
                      onSeekTo = { viewModel.playbackController.seekTo(it) },
                      onSeekBackward = { viewModel.playbackController.seekBackward(prefs.seekIntervalSeconds) },
                      onSeekForward = { viewModel.playbackController.seekForward(prefs.seekIntervalSeconds) },
                      onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                      onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                      onVolumeChange = { viewModel.playbackController.setVolumeFraction(it) },
                      onToggleFavorite = viewModel::toggleFavorite,
                      onAddToPlaylist = { trackForPlaylistDialog = it },
                      onPlayQueueIndex = { viewModel.playbackController.playQueueIndex(it) },
                      onOpenEqualizer = { navController.navigate(AudioProRoutes.EQUALIZER) },
                      onOpenSleepTimer = { navController.navigate(AudioProRoutes.SLEEP_TIMER) }
                    )
                  }

                  composable(AudioProRoutes.EQUALIZER) {
                    EqualizerScreen(
                      eqState = eqState,
                      builtInPresets = viewModel.effectsManager.builtInPresets,
                      onBack = { navController.popBackStack() },
                      onToggleEnabled = viewModel::setEqEnabled,
                      onBandLevelChange = viewModel::setEqBandLevel,
                      onApplyPreset = viewModel::applyEqPreset,
                      onToggleBassBoost = viewModel::setBassBoostEnabled,
                      onBassStrengthChange = viewModel::setBassBoostStrength,
                      onSaveCustomPreset = viewModel::saveCustomEqPreset,
                      onDeleteCustomPreset = viewModel::deleteCustomEqPreset
                    )
                  }

                  composable(AudioProRoutes.SLEEP_TIMER) {
                    SleepTimerScreen(
                      timerState = sleepTimerState,
                      onBack = { navController.popBackStack() },
                      onStartTimer = viewModel::startSleepTimer,
                      onCancelTimer = viewModel::cancelSleepTimer
                    )
                  }

                  composable(AudioProRoutes.SETTINGS) {
                    SettingsScreen(
                      preferences = prefs,
                      totalTracksCount = allTracks.size,
                      onLanguageChange = viewModel::setLanguage,
                      onThemeModeChange = viewModel::setThemeMode,
                      onSeekIntervalChange = viewModel::setSeekIntervalSeconds,
                      onRescanLibrary = { viewModel.rescanLibrary(notifyUser = true) },
                      onOpenEqualizer = { navController.navigate(AudioProRoutes.EQUALIZER) },
                      onOpenSleepTimer = { navController.navigate(AudioProRoutes.SLEEP_TIMER) },
                      onOpenAbout = { navController.navigate(AudioProRoutes.ABOUT) }
                    )
                  }

                  composable(AudioProRoutes.ABOUT) {
                    AboutScreen(onBack = { navController.popBackStack() })
                  }
                }
              }

              if (useRail && showMiniPlayer) {
                MiniPlayerBar(
                  playbackState = playbackState,
                  onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                  onNext = { viewModel.playbackController.seekToNext() },
                  onOpenNowPlaying = { navController.navigate(AudioProRoutes.NOW_PLAYING) }
                )
              }
            }
          }
        }

        trackForPlaylistDialog?.let { targetTrack ->
          AddToPlaylistDialog(
            playlists = playlists,
            onSelectPlaylist = { playlistId ->
              viewModel.addTrackToPlaylist(playlistId, targetTrack.id)
            },
            onCreatePlaylistAndAdd = { name ->
              viewModel.createPlaylistAndAddTrack(name, targetTrack.id)
            },
            onDismiss = { trackForPlaylistDialog = null }
          )
        }
      }
    }
  }
}
