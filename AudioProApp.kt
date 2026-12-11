package com.example

import android.app.Application
import android.content.Context
import com.example.data.local.AudioProDatabase
import com.example.data.mediastore.MediaStoreAudioScanner
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AudioLibraryRepository
import com.example.playback.AudioEffectsManager
import com.example.playback.PlaybackController
import com.example.playback.SleepTimerManager

class AppContainer(context: Context) {
  private val database = AudioProDatabase.getInstance(context)
  private val scanner = MediaStoreAudioScanner(context)

  val preferencesRepository = UserPreferencesRepository(context)
  val libraryRepository = AudioLibraryRepository(scanner, database.audioProDao())
  val audioEffectsManager = AudioEffectsManager()
  val sleepTimerManager = SleepTimerManager()
  val playbackController = PlaybackController(context)
}

class AudioProApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    container.playbackController.connect()
  }
}
