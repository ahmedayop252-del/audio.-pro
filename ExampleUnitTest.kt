package com.example

import com.example.model.AppLanguage
import com.example.model.ThemeMode
import com.example.playback.AudioEffectsManager
import com.example.playback.SleepTimerManager
import com.example.ui.components.formatDuration
import com.example.ui.components.formatFileSize
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

  private val mainDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setup() {
    Dispatchers.setMain(mainDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `bilingual strings resolve Arabic and English`() {
    val ar = stringsFor(AppLanguage.ARABIC)
    val en = stringsFor(AppLanguage.ENGLISH)
    assertEquals("AUDIO PRO", ar.appName)
    assertEquals("AUDIO PRO", en.appName)
    assertEquals("معادل الصوت", ar.equalizer)
    assertEquals("Equalizer", en.equalizer)
    assertEquals("مؤقت النوم", ar.sleepTimer)
    assertEquals("Sleep Timer", en.sleepTimer)
  }

  @Test
  fun `theme and language enum parsing falls back safely`() {
    assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
    assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("light"))
    assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("system"))
    assertEquals(ThemeMode.DARK, ThemeMode.fromKey("unknown"))

    assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("ar"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
    assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode(null))
  }

  @Test
  fun `duration and file size formatters format accurately`() {
    assertEquals("03:24", formatDuration(204_000L))
    assertEquals("1:01:05", formatDuration(3_665_000L))
    assertEquals("00:00", formatDuration(-50L))
    assertEquals("512 KB", formatFileSize(512 * 1024L))
    assertEquals("4.5 MB", formatFileSize((4.5 * 1024 * 1024).toLong()))
  }

  @Test
  fun `equalizer manager applies presets and clamps band levels`() {
    val manager = AudioEffectsManager()
    assertEquals(6, manager.builtInPresets.size)
    val rock = manager.builtInPresets.first { it.name == "Rock" }
    manager.applyPreset(rock)
    assertTrue(manager.state.value.isEnabled)
    assertEquals("Rock", manager.state.value.activePresetName)
    assertTrue(manager.state.value.bassBoostEnabled)

    manager.setBandLevel(0, 99999)
    assertEquals(manager.state.value.maxLevelMb, manager.state.value.bandLevelsMb[0])
    assertEquals("Custom", manager.state.value.activePresetName)
  }

  @Test
  fun `sleep timer manager starts and cancels cleanly`() {
    val timer = SleepTimerManager()
    timer.startTimer(15) {}
    assertTrue(timer.state.value.isActive)
    assertEquals(15 * 60_000L, timer.state.value.totalMillis)

    timer.cancelTimer()
    assertFalse(timer.state.value.isActive)
    assertEquals(0L, timer.state.value.remainingMillis)
  }
}
