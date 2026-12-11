package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.local.PlaylistWithTrackIds
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import java.util.Locale
import kotlin.math.abs

fun formatDuration(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0) {
    String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format(Locale.US, "%02d:%02d", minutes, seconds)
  }
}

fun formatFileSize(bytes: Long): String {
  if (bytes <= 0L) return "0 KB"
  val kb = bytes / 1024.0
  val mb = kb / 1024.0
  return if (mb >= 1.0) {
    String.format(Locale.US, "%.1f MB", mb)
  } else {
    String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioProTopBar(
  title: String,
  onBack: (() -> Unit)? = null,
  actions: @Composable () -> Unit = {}
) {
  val strings = LocalStrings.current
  TopAppBar(
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    },
    navigationIcon = {
      if (onBack != null) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("top_bar_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.back
          )
        }
      }
    },
    actions = { actions() },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = Color.Transparent,
      titleContentColor = MaterialTheme.colorScheme.onBackground,
      navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
      actionIconContentColor = MaterialTheme.colorScheme.onBackground
    )
  )
}

@Composable
fun AlbumArtwork(
  artworkUri: android.net.Uri?,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  size: Dp = 52.dp,
  cornerRadius: Dp = 14.dp,
  iconSize: Dp = 26.dp
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(cornerRadius))
      .background(
        Brush.linearGradient(
          colors = listOf(EmeraldDeep, EmeraldPrimary.copy(alpha = 0.7f))
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    if (artworkUri != null) {
      SubcomposeAsyncImage(
        model = artworkUri,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        error = {
          ArtworkFallbackIcon(iconSize = iconSize)
        },
        loading = {
          ArtworkFallbackIcon(iconSize = iconSize)
        }
      )
    } else {
      ArtworkFallbackIcon(iconSize = iconSize)
    }
  }
}

@Composable
private fun ArtworkFallbackIcon(iconSize: Dp) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.linearGradient(
          colors = listOf(Color(0xFF0A3A2A), EmeraldDeep)
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Rounded.MusicNote,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(iconSize)
    )
  }
}

@Composable
fun SoundwaveVisualizer(
  isAnimating: Boolean,
  barCount: Int = 22,
  barColor: Color = EmeraldBright,
  modifier: Modifier = Modifier
) {
  val transition = rememberInfiniteTransition(label = "soundwave")
  val phase by transition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * Math.PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wave_phase"
  )

  Canvas(modifier = modifier) {
    val gap = size.width / (barCount * 2f)
    val barWidth = gap.coerceAtLeast(3f)
    val step = size.width / barCount
    for (i in 0 until barCount) {
      val norm = if (isAnimating) {
        0.25f + 0.75f * abs(kotlin.math.sin(phase + i * 0.55f))
      } else {
        0.22f + 0.38f * abs(kotlin.math.sin(i * 0.65f))
      }
      val barHeight = size.height * norm
      val x = i * step + (step - barWidth) / 2f
      val y = (size.height - barHeight) / 2f
      drawRoundRect(
        color = barColor.copy(alpha = if (isAnimating) 0.9f else 0.45f),
        topLeft = Offset(x, y),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
      )
    }
  }
}

@Composable
fun TrackItemRow(
  track: AudioTrack,
  isPlaying: Boolean,
  isCurrentTrack: Boolean,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onAddToPlaylist: () -> Unit,
  extraMenuContent: (@Composable (dismiss: () -> Unit) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val strings = LocalStrings.current
  var menuExpanded by remember { mutableStateOf(false) }

  val containerColor = if (isCurrentTrack) {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
  } else {
    MaterialTheme.colorScheme.surfaceContainer
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("track_row_${track.id}"),
    color = containerColor,
    shape = RoundedCornerShape(16.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(contentAlignment = Alignment.Center) {
        AlbumArtwork(
          artworkUri = track.albumArtUri,
          contentDescription = track.title,
          size = 50.dp,
          cornerRadius = 12.dp
        )
        if (isCurrentTrack) {
          Box(
            modifier = Modifier
              .size(50.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.52f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = EmeraldBright,
              modifier = Modifier.size(24.dp)
            )
          }
        }
      }

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = track.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = if (isCurrentTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = "${track.artist} • ${formatDuration(track.durationMs)} • ${track.formatLabel}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "${track.album} • ${formatFileSize(track.sizeBytes)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("fav_toggle_${track.id}")
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = if (isFavorite) strings.removeFavorite else strings.addFavorite,
          tint = if (isFavorite) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Box {
        IconButton(
          onClick = { menuExpanded = true },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("track_menu_${track.id}")
        ) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = strings.addToPlaylist,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false }
        ) {
          DropdownMenuItem(
            text = { Text(strings.addToPlaylist) },
            leadingIcon = {
              Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null)
            },
            onClick = {
              menuExpanded = false
              onAddToPlaylist()
            }
          )
          DropdownMenuItem(
            text = { Text(if (isFavorite) strings.removeFavorite else strings.addFavorite) },
            leadingIcon = {
              Icon(
                if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = null
              )
            },
            onClick = {
              menuExpanded = false
              onToggleFavorite()
            }
          )
          extraMenuContent?.invoke { menuExpanded = false }
        }
      }
    }
  }
}

@Composable
fun MiniPlayerBar(
  playbackState: PlaybackUiState,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onOpenNowPlaying: () -> Unit,
  modifier: Modifier = Modifier
) {
  val track = playbackState.currentTrack ?: return
  val strings = LocalStrings.current
  val progress = if (playbackState.durationMs > 0L) {
    (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
  } else 0f

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 6.dp)
      .clip(RoundedCornerShape(20.dp))
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
      .clickable(onClick = onOpenNowPlaying)
      .testTag("mini_player_bar"),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation = 6.dp,
    shape = RoundedCornerShape(20.dp)
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        AlbumArtwork(
          artworkUri = track.albumArtUri,
          contentDescription = track.title,
          size = 44.dp,
          cornerRadius = 11.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = track.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        IconButton(
          onClick = onTogglePlayPause,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("mini_player_play_pause")
        ) {
          Icon(
            imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = strings.nowPlaying,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
          )
        }
        IconButton(
          onClick = onNext,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("mini_player_next")
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = strings.nowPlaying,
            tint = MaterialTheme.colorScheme.onSurface
          )
        }
      }
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
      )
    }
  }
}

@Composable
fun PermissionRequestCard(
  onRequestPermission: () -> Unit,
  modifier: Modifier = Modifier
) {
  val strings = LocalStrings.current
  Box(
    modifier = modifier
      .fillMaxSize()
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
      tonalElevation = 4.dp,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Rounded.Headphones,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
          )
        }
        Spacer(Modifier.height(16.dp))
        Text(
          text = strings.permissionTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
          text = strings.permissionRationale,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(
          onClick = onRequestPermission,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("grant_audio_permission_button")
        ) {
          Text(
            text = strings.grantPermission,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
          )
        }
        Spacer(Modifier.height(10.dp))
        val context = LocalContext.current
        OutlinedButton(
          onClick = {
            val intent = Intent(
              Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
              Uri.fromParts("package", context.packageName, null)
            )
            context.startActivity(intent)
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("open_app_settings_button")
        ) {
          Text(
            text = strings.settings,
            style = MaterialTheme.typography.labelLarge
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(
      modifier = Modifier
        .size(76.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp)
      )
    }
    Spacer(Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(20.dp))
      OutlinedButton(
        onClick = onAction,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .height(48.dp)
          .testTag("empty_state_action_button")
      ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(actionLabel)
      }
    }
  }
}

@Composable
fun AddToPlaylistDialog(
  playlists: List<PlaylistWithTrackIds>,
  onSelectPlaylist: (Long) -> Unit,
  onCreatePlaylistAndAdd: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var newName by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.addToPlaylist, fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            placeholder = { Text(strings.playlistNameHint) },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("dialog_new_playlist_input")
          )
          Spacer(Modifier.width(8.dp))
          IconButton(
            onClick = {
              if (newName.isNotBlank()) {
                onCreatePlaylistAndAdd(newName.trim())
                onDismiss()
              }
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("dialog_create_playlist_button")
          ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.createPlaylist, tint = MaterialTheme.colorScheme.primary)
          }
        }
        Spacer(Modifier.height(12.dp))
        if (playlists.isEmpty()) {
          Text(
            text = strings.noPlaylistsSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        } else {
          LazyColumn(modifier = Modifier.height(180.dp)) {
            items(playlists, key = { it.id }) { playlist ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onSelectPlaylist(playlist.id)
                    onDismiss()
                  }
                  .padding(vertical = 12.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(playlist.name, style = MaterialTheme.typography.titleSmall)
                  Text(
                    strings.tracksCount(playlist.trackIds.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.close) }
    }
  )
}
