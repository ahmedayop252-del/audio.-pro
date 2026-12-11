package com.example.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.AudioProApp
import com.example.MainActivity
import com.example.R

class PlaybackService : MediaSessionService() {

  private var mediaSession: MediaSession? = null
  private var exoPlayer: ExoPlayer? = null

  @OptIn(UnstableApi::class)
  override fun onCreate() {
    super.onCreate()

    val audioAttributes = AudioAttributes.Builder()
      .setUsage(C.USAGE_MEDIA)
      .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
      .build()

    val player = ExoPlayer.Builder(this)
      .setAudioAttributes(audioAttributes, true)
      .setHandleAudioBecomingNoisy(true)
      .setWakeMode(C.WAKE_MODE_LOCAL)
      .build()

    val effectsManager = (application as? AudioProApp)?.container?.audioEffectsManager

    player.addListener(object : Player.Listener {
      override fun onAudioSessionIdChanged(audioSessionId: Int) {
        effectsManager?.attachToSession(audioSessionId)
      }
    })

    if (player.audioSessionId != C.AUDIO_SESSION_ID_UNSET) {
      effectsManager?.attachToSession(player.audioSessionId)
    }

    exoPlayer = player

    val sessionIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(EXTRA_OPEN_NOW_PLAYING, true)
    }
    val pendingIntent = PendingIntent.getActivity(
      this,
      0,
      sessionIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
      .setChannelName(R.string.playback_channel_name)
      .build()
      .apply {
        setSmallIcon(R.drawable.ic_notification_music)
      }
    setMediaNotificationProvider(notificationProvider)

    mediaSession = MediaSession.Builder(this, player)
      .setSessionActivity(pendingIntent)
      .build()
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
    return mediaSession
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    val player = mediaSession?.player
    if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
      stopSelf()
    }
  }

  override fun onDestroy() {
    (application as? AudioProApp)?.container?.audioEffectsManager?.releaseEffects()
    mediaSession?.run {
      player.release()
      release()
      mediaSession = null
    }
    exoPlayer = null
    super.onDestroy()
  }

  companion object {
    const val EXTRA_OPEN_NOW_PLAYING = "extra_open_now_playing"
  }
}
