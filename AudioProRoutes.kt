package com.example.ui.navigation

object AudioProRoutes {
  const val SPLASH = "splash"
  const val HOME = "home"
  const val LIBRARY = "library"
  const val ALL_SONGS = "all_songs"
  const val ALBUMS = "albums"
  const val ALBUM_DETAIL = "album_detail/{albumId}"
  const val ARTISTS = "artists"
  const val ARTIST_DETAIL = "artist_detail/{artistName}"
  const val FOLDERS = "folders"
  const val FOLDER_DETAIL = "folder_detail/{folderPath}"
  const val PLAYLISTS = "playlists"
  const val PLAYLIST_DETAIL = "playlist_detail/{playlistId}"
  const val FAVORITES = "favorites"
  const val NOW_PLAYING = "now_playing"
  const val EQUALIZER = "equalizer"
  const val SLEEP_TIMER = "sleep_timer"
  const val SETTINGS = "settings"
  const val ABOUT = "about"

  fun albumDetail(albumId: Long): String = "album_detail/$albumId"
  fun artistDetail(artistName: String): String =
    "artist_detail/${android.net.Uri.encode(artistName)}"
  fun folderDetail(folderPath: String): String =
    "folder_detail/${android.net.Uri.encode(folderPath)}"
  fun playlistDetail(playlistId: Long): String = "playlist_detail/$playlistId"
}
