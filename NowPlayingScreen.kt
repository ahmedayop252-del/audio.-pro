package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.model.RepeatMode
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.SoundwaveVisualizer
import com.example.ui.components.formatDuration
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.EmeraldBright

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
  playbackState: PlaybackUiState,
  isFavorite: Boolean,
  seekIntervalSeconds: Int,
  onBack: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onSeekBackward: () -> Unit,
  onSeekForward: () -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit,
  onVolumeChange: (Float) -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onAddToPlaylist: (AudioTrack) -> Unit,
  onPlayQueueIndex: (Int) -> Unit,
  onOpenEqualizer: () -> Unit,
  onOpenSleepTimer: () -> Unit
) {
  val strings = LocalStrings.current
  val track = playbackState.currentTrack
  var showQueueSheet by remember { mutableStateOf(false) }

  var isDraggingSeek by remember { mutableStateOf(false) }
  var dragFraction by remember { mutableFloatStateOf(0f) }

  val artworkScale by animateFloatAsState(
    targetValue = if (playbackState.isPlaying) 1f else 0.92f,
    animationSpec = spring(),
    label = "artwork_scale"
  )

  val durationMs = playbackState.durationMs.coerceAtLeast(1L)
  val liveFraction = (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
  val sliderValue = if (isDraggingSeek) dragFraction else liveFraction
  val displayPositionMs = if (isDraggingSeek) (dragFraction * durationMs).toLong() else playbackState.positionMs

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
          )
        )
      )
      .testTag("now_playing_screen"),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Top Controls Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_back_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = strings.back,
            modifier = Modifier.size(30.dp)
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = strings.nowPlaying,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          if (track != null) {
            Text(
              text = track.formatLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold
            )
          }
        }

        Row {
          IconButton(
            onClick = { track?.let { onToggleFavorite(it.id) } },
            enabled = track != null,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("now_playing_favorite_button")
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription = if (isFavorite) strings.removeFavorite else strings.addFavorite,
              tint = if (isFavorite) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onSurface
            )
          }
          IconButton(
            onClick = { showQueueSheet = true },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("now_playing_queue_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
              contentDescription = strings.queueTitle
            )
          }
        }
      }

      Spacer(Modifier.height(16.dp))

      // Album Artwork Hero with Emerald Halo
      Box(
        modifier = Modifier
          .size(250.dp)
          .scale(artworkScale)
          .clip(RoundedCornerShape(32.dp))
          .border(
            width = 2.dp,
            brush = Brush.linearGradient(
              listOf(EmeraldBright.copy(alpha = 0.7f), MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ),
            shape = RoundedCornerShape(32.dp)
          ),
        contentAlignment = Alignment.Center
      ) {
        AlbumArtwork(
          artworkUri = track?.albumArtUri,
          contentDescription = track?.title ?: strings.nowPlaying,
          size = 250.dp,
          cornerRadius = 32.dp,
          iconSize = 84.dp
        )
      }

      Spacer(Modifier.height(16.dp))

      SoundwaveVisualizer(
        isAnimating = playbackState.isPlaying,
        barCount = 28,
        barColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .fillMaxWidth(0.75f)
          .height(34.dp)
      )

      Spacer(Modifier.height(14.dp))

      // Track Title & Artist
      Text(
        text = track?.title ?: strings.noAudioFound,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth()
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = if (track != null) "${track.artist} • ${track.album}" else strings.tagline,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(Modifier.height(18.dp))

      // Seek Slider + Timestamps
      Slider(
        value = sliderValue,
        onValueChange = {
          isDraggingSeek = true
          dragFraction = it
        },
        onValueChangeFinished = {
          isDraggingSeek = false
          onSeekTo((dragFraction * durationMs).toLong())
        },
        colors = SliderDefaults.colors(
          thumbColor = MaterialTheme.colorScheme.primary,
          activeTrackColor = MaterialTheme.colorScheme.primary,
          inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("now_playing_seek_slider")
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = formatDuration(displayPositionMs),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          text = formatDuration(playbackState.durationMs),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Spacer(Modifier.height(14.dp))

      // Primary Playback Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onToggleShuffle,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_shuffle_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.Shuffle,
            contentDescription = if (playbackState.shuffleEnabled) strings.shuffleOn else strings.shuffleOff,
            tint = if (playbackState.shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        IconButton(
          onClick = onPrevious,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_prev_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipPrevious,
            contentDescription = strings.back,
            modifier = Modifier.size(34.dp)
          )
        }

        Surface(
          onClick = onTogglePlayPause,
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          tonalElevation = 6.dp,
          modifier = Modifier
            .size(72.dp)
            .testTag("now_playing_play_pause_button")
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = strings.nowPlaying,
              modifier = Modifier.size(38.dp)
            )
          }
        }

        IconButton(
          onClick = onNext,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_next_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = strings.nowPlaying,
            modifier = Modifier.size(34.dp)
          )
        }

        IconButton(
          onClick = onCycleRepeat,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("now_playing_repeat_button")
        ) {
          Icon(
            imageVector = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            contentDescription = when (playbackState.repeatMode) {
              RepeatMode.OFF -> strings.repeatOff
              RepeatMode.ALL -> strings.repeatAll
              RepeatMode.ONE -> strings.repeatOne
            },
            tint = if (playbackState.repeatMode != RepeatMode.OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Seek Step (-10s / +10s) + Quick Tools Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onSeekBackward,
          modifier = Modifier.testTag("now_playing_rewind_button")
        ) {
          Icon(Icons.Rounded.Replay10, contentDescription = "-${seekIntervalSeconds}s")
        }
        IconButton(
          onClick = onOpenEqualizer,
          modifier = Modifier.testTag("now_playing_eq_button")
        ) {
          Icon(Icons.Rounded.Equalizer, contentDescription = strings.equalizer)
        }
        IconButton(
          onClick = { track?.let(onAddToPlaylist) },
          enabled = track != null,
          modifier = Modifier.testTag("now_playing_playlist_button")
        ) {
          Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = strings.addToPlaylist)
        }
        IconButton(
          onClick = onOpenSleepTimer,
          modifier = Modifier.testTag("now_playing_timer_button")
        ) {
          Icon(Icons.Rounded.Bedtime, contentDescription = strings.sleepTimer)
        }
        IconButton(
          onClick = onSeekForward,
          modifier = Modifier.testTag("now_playing_forward_button")
        ) {
          Icon(Icons.Rounded.Forward10, contentDescription = "+${seekIntervalSeconds}s")
        }
      }

      Spacer(Modifier.height(8.dp))

      // Volume Slider
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
          contentDescription = strings.volumeLabel,
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
          value = playbackState.volumeFraction,
          onValueChange = onVolumeChange,
          colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
          ),
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 8.dp)
            .testTag("now_playing_volume_slider")
        )
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = strings.volumeLabel,
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }

  if (showQueueSheet) {
    ModalBottomSheet(onDismissRequest = { showQueueSheet = false }) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
          text = strings.queueTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(modifier = Modifier.height(320.dp)) {
          itemsIndexed(playbackState.queue) { idx, qTrack ->
            val active = idx == playbackState.currentIndex
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                  else Color.Transparent
                )
                .clickable {
                  onPlayQueueIndex(idx)
                  showQueueSheet = false
                }
                .padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AlbumArtwork(
                artworkUri = qTrack.albumArtUri,
                contentDescription = qTrack.title,
                size = 42.dp,
                cornerRadius = 10.dp
              )
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = qTrack.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                  color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${qTrack.artist} • ${formatDuration(qTrack.durationMs)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1
                )
              }
            }
          }
        }
      }
    }
  }
}
