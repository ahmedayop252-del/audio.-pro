package com.example.playback

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.model.RepeatMode
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlaybackController(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var mediaController: MediaController? = null
  private var positionJob: Job? = null

  private val trackLookup = mutableMapOf<String, AudioTrack>()
  private var activeQueue: List<AudioTrack> = emptyList()

  private val _uiState = MutableStateFlow(
    PlaybackUiState(volumeFraction = readSystemVolumeFraction())
  )
  val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

  private var pendingPlayRequest: Pair<List<AudioTrack>, Int>? = null

  fun connect() {
    if (controllerFuture != null) return
    val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
    val future = MediaController.Builder(context, token).buildAsync()
    controllerFuture = future
    future.addListener(
      {
        try {
          val controller = future.get()
          mediaController = controller
          attachPlayerListener(controller)
          syncFromPlayer(controller)
          pendingPlayRequest?.let { (tracks, index) ->
            pendingPlayRequest = null
            playQueueInternal(controller, tracks, index)
          }
        } catch (_: Exception) {
          controllerFuture = null
        }
      },
      ContextCompat.getMainExecutor(context)
    )
  }

  fun updateLibraryCatalog(tracks: List<AudioTrack>) {
    trackLookup.clear()
    tracks.forEach { trackLookup[it.id.toString()] = it }
    mediaController?.let { syncFromPlayer(it) }
  }

  fun playTracks(tracks: List<AudioTrack>, startIndex: Int = 0) {
    if (tracks.isEmpty()) return
    tracks.forEach { trackLookup[it.id.toString()] = it }
    val safeIndex = startIndex.coerceIn(tracks.indices)
    val controller = mediaController
    if (controller == null) {
      pendingPlayRequest = tracks to safeIndex
      connect()
      return
    }
    playQueueInternal(controller, tracks, safeIndex)
  }

  private fun playQueueInternal(
    controller: MediaController,
    tracks: List<AudioTrack>,
    startIndex: Int
  ) {
    activeQueue = tracks
    val mediaItems = tracks.map { track ->
      val metadataBuilder = MediaMetadata.Builder()
        .setTitle(track.title)
        .setArtist(track.artist)
        .setAlbumTitle(track.album)
      track.albumArtUri?.let { metadataBuilder.setArtworkUri(it) }
      MediaItem.Builder()
        .setMediaId(track.id.toString())
        .setUri(track.contentUri)
        .setMediaMetadata(metadataBuilder.build())
        .build()
    }
    controller.setMediaItems(mediaItems, startIndex, 0L)
    controller.prepare()
    controller.play()
    syncFromPlayer(controller)
  }

  fun togglePlayPause() {
    val controller = mediaController ?: return
    if (controller.isPlaying) {
      controller.pause()
    } else {
      if (controller.playbackState == Player.STATE_ENDED && controller.mediaItemCount > 0) {
        controller.seekTo(0, 0L)
      }
      controller.play()
    }
  }

  fun pause() {
    mediaController?.pause()
  }

  fun seekToNext() {
    val controller = mediaController ?: return
    if (controller.hasNextMediaItem()) {
      controller.seekToNextMediaItem()
    } else if (controller.mediaItemCount > 0) {
      controller.seekTo(0, 0L)
    }
    if (!controller.isPlaying && controller.mediaItemCount > 0) {
      controller.prepare()
      controller.play()
    }
  }

  fun seekToPrevious() {
    val controller = mediaController ?: return
    if (controller.currentPosition > 3000L) {
      controller.seekTo(0L)
    } else if (controller.hasPreviousMediaItem()) {
      controller.seekToPreviousMediaItem()
    } else {
      controller.seekTo(0L)
    }
    if (!controller.isPlaying && controller.mediaItemCount > 0) {
      controller.prepare()
      controller.play()
    }
  }

  fun seekTo(positionMs: Long) {
    val controller = mediaController ?: return
    val clamped = positionMs.coerceIn(0L, controller.duration.coerceAtLeast(0L))
    controller.seekTo(clamped)
    _uiState.update { it.copy(positionMs = clamped) }
  }

  fun seekForward(seconds: Int) {
    val controller = mediaController ?: return
    val duration = controller.duration.coerceAtLeast(0L)
    val target = (controller.currentPosition + seconds * 1000L).coerceAtMost(duration)
    seekTo(target)
  }

  fun seekBackward(seconds: Int) {
    val controller = mediaController ?: return
    val target = (controller.currentPosition - seconds * 1000L).coerceAtLeast(0L)
    seekTo(target)
  }

  fun toggleShuffle() {
    val controller = mediaController ?: return
    controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    syncFromPlayer(controller)
  }

  fun cycleRepeatMode() {
    val controller = mediaController ?: return
    val nextMode = when (controller.repeatMode) {
      Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
      Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
      else -> Player.REPEAT_MODE_OFF
    }
    controller.repeatMode = nextMode
    syncFromPlayer(controller)
  }

  fun playQueueIndex(index: Int) {
    val controller = mediaController ?: return
    if (index in 0 until controller.mediaItemCount) {
      controller.seekTo(index, 0L)
      controller.play()
    }
  }

  fun setVolumeFraction(fraction: Float) {
    val clamped = fraction.coerceIn(0f, 1f)
    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    val targetVol = (clamped * maxVol).toInt().coerceIn(0, maxVol)
    try {
      audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
    } catch (_: SecurityException) {
      // Fallback to player volume if Do Not Disturb restricts stream changes
      mediaController?.volume = clamped
    }
    _uiState.update { it.copy(volumeFraction = clamped) }
  }

  fun refreshSystemVolume() {
    _uiState.update { it.copy(volumeFraction = readSystemVolumeFraction()) }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  private fun readSystemVolumeFraction(): Float {
    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    if (maxVol <= 0) return 0.75f
    val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    return (current.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)
  }

  private fun attachPlayerListener(controller: MediaController) {
    controller.addListener(object : Player.Listener {
      override fun onIsPlayingChanged(isPlaying: Boolean) {
        syncFromPlayer(controller)
        if (isPlaying) startPositionPolling() else stopPositionPolling()
      }

      override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        syncFromPlayer(controller)
      }

      override fun onPlaybackStateChanged(playbackState: Int) {
        syncFromPlayer(controller)
      }

      override fun onRepeatModeChanged(repeatMode: Int) {
        syncFromPlayer(controller)
      }

      override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        syncFromPlayer(controller)
      }

      override fun onPlayerError(error: PlaybackException) {
        val msg = error.localizedMessage ?: "Unsupported or corrupted audio file"
        _uiState.update { it.copy(errorMessage = msg, isPlaying = false) }
        if (controller.hasNextMediaItem() && controller.mediaItemCount > 1) {
          controller.seekToNextMediaItem()
          controller.prepare()
          controller.play()
        }
      }
    })
  }

  private fun syncFromPlayer(controller: MediaController) {
    val currentId = controller.currentMediaItem?.mediaId
    val resolvedTrack = currentId?.let { trackLookup[it] }
      ?: activeQueue.getOrNull(controller.currentMediaItemIndex)
    val duration = controller.duration.takeIf { it > 0L }
      ?: resolvedTrack?.durationMs
      ?: 0L
    val mappedRepeat = when (controller.repeatMode) {
      Player.REPEAT_MODE_ALL -> RepeatMode.ALL
      Player.REPEAT_MODE_ONE -> RepeatMode.ONE
      else -> RepeatMode.OFF
    }
    _uiState.update {
      it.copy(
        currentTrack = resolvedTrack,
        queue = activeQueue,
        currentIndex = controller.currentMediaItemIndex,
        isPlaying = controller.isPlaying,
        positionMs = controller.currentPosition.coerceAtLeast(0L),
        durationMs = duration,
        shuffleEnabled = controller.shuffleModeEnabled,
        repeatMode = mappedRepeat,
        volumeFraction = readSystemVolumeFraction()
      )
    }
    if (controller.isPlaying) {
      startPositionPolling()
    }
  }

  private fun startPositionPolling() {
    if (positionJob?.isActive == true) return
    positionJob = scope.launch {
      while (true) {
        val controller = mediaController
        if (controller != null && controller.isPlaying) {
          val duration = controller.duration.takeIf { it > 0L }
            ?: _uiState.value.currentTrack?.durationMs
            ?: 0L
          _uiState.update {
            it.copy(
              positionMs = controller.currentPosition.coerceAtLeast(0L),
              durationMs = duration
            )
          }
        } else {
          break
        }
        delay(250L)
      }
    }
  }

  private fun stopPositionPolling() {
    positionJob?.cancel()
    positionJob = null
  }
}
