package com.example.data.mediastore

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.core.net.toUri
import com.example.model.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

class MediaStoreAudioScanner(private val context: Context) {

  private val contentResolver: ContentResolver = context.contentResolver

  suspend fun scanDeviceAudio(): List<AudioTrack> = withContext(Dispatchers.IO) {
    val tracks = mutableListOf<AudioTrack>()
    val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
      MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    }

    val projection = mutableListOf(
      MediaStore.Audio.Media._ID,
      MediaStore.Audio.Media.TITLE,
      MediaStore.Audio.Media.ARTIST,
      MediaStore.Audio.Media.ALBUM,
      MediaStore.Audio.Media.ALBUM_ID,
      MediaStore.Audio.Media.DURATION,
      MediaStore.Audio.Media.SIZE,
      MediaStore.Audio.Media.MIME_TYPE,
      MediaStore.Audio.Media.DISPLAY_NAME,
      MediaStore.Audio.Media.DATE_ADDED,
      MediaStore.Audio.Media.DATA
    ).apply {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        add(MediaStore.Audio.Media.RELATIVE_PATH)
      }
    }.toTypedArray()

    // Query all playable audio files (excluding pending or trashed files)
    val selection = buildString {
      append("${MediaStore.Audio.Media.SIZE} > 0")
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        append(" AND ${MediaStore.Audio.Media.IS_PENDING} = 0")
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        append(" AND ${MediaStore.Audio.Media.IS_TRASHED} = 0")
      }
    }
    val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

    try {
      contentResolver.query(
        collection,
        projection,
        selection,
        null,
        sortOrder
      )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
        val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
        val displayNameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
        val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
        val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
        val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
        } else -1

        while (cursor.moveToNext()) {
          val id = cursor.getLong(idCol)
          val displayName = cursor.getString(displayNameCol) ?: "Audio_$id"
          val rawTitle = cursor.getString(titleCol)?.takeIf { it.isNotBlank() }
            ?: displayName.substringBeforeLast('.')
          val artist = cursor.getString(artistCol)
            ?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown Artist"
          val album = cursor.getString(albumCol)
            ?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown Album"
          val albumId = cursor.getLong(albumIdCol)
          val duration = cursor.getLong(durationCol).coerceAtLeast(0L)
          val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
          val mimeType = cursor.getString(mimeCol) ?: "audio/*"
          val dateAdded = cursor.getLong(dateAddedCol)
          val filePath = if (dataCol >= 0) cursor.getString(dataCol) else null
          val relPath = if (relPathCol >= 0) cursor.getString(relPathCol) else null

          val (folderPath, folderName) = resolveFolder(filePath, relPath)
          val formatLabel = resolveFormatLabel(displayName, mimeType)

          val contentUri = ContentUris.withAppendedId(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            id
          )
          val albumArtUri = if (albumId > 0) {
            ContentUris.withAppendedId(
              "content://media/external/audio/albumart".toUri(),
              albumId
            )
          } else null

          tracks.add(
            AudioTrack(
              id = id,
              title = rawTitle,
              artist = artist,
              album = album,
              albumId = albumId,
              durationMs = duration,
              sizeBytes = size,
              mimeType = mimeType,
              formatLabel = formatLabel,
              contentUri = contentUri,
              albumArtUri = albumArtUri,
              folderName = folderName,
              folderPath = folderPath,
              dateAddedSec = dateAdded,
              displayName = displayName
            )
          )
        }
      }
    } catch (_: SecurityException) {
      return@withContext emptyList()
    } catch (_: Exception) {
      return@withContext emptyList()
    }

    tracks
  }

  fun observeAudioStoreChanges(): Flow<Unit> = callbackFlow {
    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
      override fun onChange(selfChange: Boolean) {
        trySend(Unit)
      }
    }
    contentResolver.registerContentObserver(
      MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
      true,
      observer
    )
    awaitClose {
      contentResolver.unregisterContentObserver(observer)
    }
  }

  private fun resolveFolder(filePath: String?, relativePath: String?): Pair<String, String> {
    if (!relativePath.isNullOrBlank()) {
      val trimmed = relativePath.trimEnd('/')
      val name = trimmed.substringAfterLast('/').ifBlank { "Internal Storage" }
      return trimmed to name
    }
    if (!filePath.isNullOrBlank()) {
      val parent = File(filePath).parentFile
      if (parent != null) {
        return parent.absolutePath to parent.name.ifBlank { "Root" }
      }
    }
    return "Music" to "Music"
  }

  private fun resolveFormatLabel(displayName: String, mimeType: String): String {
    val ext = displayName.substringAfterLast('.', "").uppercase(Locale.ROOT)
    if (ext in setOf("MP3", "WAV", "AAC", "FLAC", "OGG", "M4A", "OPUS", "WMA", "AMR", "3GP")) {
      return ext
    }
    return when {
      mimeType.contains("mpeg", ignoreCase = true) -> "MP3"
      mimeType.contains("flac", ignoreCase = true) -> "FLAC"
      mimeType.contains("wav", ignoreCase = true) || mimeType.contains("wave", ignoreCase = true) -> "WAV"
      mimeType.contains("aac", ignoreCase = true) || mimeType.contains("mp4", ignoreCase = true) -> "M4A"
      mimeType.contains("opus", ignoreCase = true) -> "OPUS"
      mimeType.contains("ogg", ignoreCase = true) -> "OGG"
      mimeType.contains("wma", ignoreCase = true) -> "WMA"
      else -> ext.ifBlank { "AUDIO" }
    }
  }
}
