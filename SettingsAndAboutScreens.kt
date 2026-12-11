package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.UserPreferences
import com.example.model.AppLanguage
import com.example.model.ThemeMode
import com.example.ui.components.AudioProTopBar
import com.example.ui.i18n.LocalStrings

@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  totalTracksCount: Int,
  onLanguageChange: (AppLanguage) -> Unit,
  onThemeModeChange: (ThemeMode) -> Unit,
  onSeekIntervalChange: (Int) -> Unit,
  onRescanLibrary: () -> Unit,
  onOpenEqualizer: () -> Unit,
  onOpenSleepTimer: () -> Unit,
  onOpenAbout: () -> Unit,
  onBack: (() -> Unit)? = null
) {
  val strings = LocalStrings.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("settings_screen")
  ) {
    AudioProTopBar(title = strings.settings, onBack = onBack)

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Language Selector
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(10.dp))
              Text(
                text = strings.languageLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
            }
            Spacer(Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              LanguageOptionChip(
                label = strings.arabic,
                selected = preferences.language == AppLanguage.ARABIC,
                onClick = { onLanguageChange(AppLanguage.ARABIC) },
                modifier = Modifier
                  .weight(1f)
                  .testTag("lang_arabic_button")
              )
              LanguageOptionChip(
                label = strings.english,
                selected = preferences.language == AppLanguage.ENGLISH,
                onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                modifier = Modifier
                  .weight(1f)
                  .testTag("lang_english_button")
              )
            }
          }
        }
      }

      // Theme Selector (3 modes: Dark, Light, System)
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(10.dp))
              Text(
                text = strings.themeLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
            }
            Spacer(Modifier.height(10.dp))

            ThemeModeRow(
              icon = Icons.Rounded.DarkMode,
              label = strings.themeDark,
              selected = preferences.themeMode == ThemeMode.DARK,
              onClick = { onThemeModeChange(ThemeMode.DARK) },
              testTag = "theme_dark_option"
            )
            Spacer(Modifier.height(6.dp))
            ThemeModeRow(
              icon = Icons.Rounded.LightMode,
              label = strings.themeLight,
              selected = preferences.themeMode == ThemeMode.LIGHT,
              onClick = { onThemeModeChange(ThemeMode.LIGHT) },
              testTag = "theme_light_option"
            )
            Spacer(Modifier.height(6.dp))
            ThemeModeRow(
              icon = Icons.Rounded.BrightnessAuto,
              label = strings.themeSystem,
              selected = preferences.themeMode == ThemeMode.SYSTEM,
              onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
              testTag = "theme_system_option"
            )
          }
        }
      }

      // Playback Settings (Seek Step)
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.FastForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(10.dp))
              Text(
                text = strings.playbackSettings,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = strings.seekIntervalLabel,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(5, 10, 15, 30).forEach { secs ->
                FilterChip(
                  selected = preferences.seekIntervalSeconds == secs,
                  onClick = { onSeekIntervalChange(secs) },
                  label = { Text(strings.secondsShort(secs)) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                  )
                )
              }
            }
          }
        }
      }

      // Navigation Rows
      item {
        SettingsActionRow(
          icon = Icons.Rounded.Refresh,
          title = strings.rescanLibrary,
          subtitle = strings.songsCount(totalTracksCount),
          onClick = onRescanLibrary,
          testTag = "settings_rescan_row"
        )
      }
      item {
        SettingsActionRow(
          icon = Icons.Rounded.Equalizer,
          title = strings.equalizerSettings,
          subtitle = strings.presets,
          onClick = onOpenEqualizer,
          testTag = "settings_equalizer_row"
        )
      }
      item {
        SettingsActionRow(
          icon = Icons.Rounded.Bedtime,
          title = strings.sleepTimerSettings,
          subtitle = strings.sleepTimer,
          onClick = onOpenSleepTimer,
          testTag = "settings_sleep_timer_row"
        )
      }
      item {
        SettingsActionRow(
          icon = Icons.Rounded.Info,
          title = strings.aboutApp,
          subtitle = strings.appVersionLabel,
          onClick = onOpenAbout,
          testTag = "settings_about_row"
        )
      }
    }
  }
}

@Composable
private fun LanguageOptionChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(14.dp)
  ) {
    Box(
      modifier = Modifier.padding(vertical = 12.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
      )
    }
  }
}

@Composable
private fun ThemeModeRow(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerHigh,
    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
    shape = RoundedCornerShape(14.dp)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.width(12.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        modifier = Modifier.weight(1f)
      )
      RadioButton(selected = selected, onClick = onClick)
    }
  }
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(18.dp)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      }
      Spacer(Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
  val strings = LocalStrings.current
  val formats = listOf("MP3", "WAV", "AAC", "FLAC", "OGG", "M4A", "OPUS", "WMA")

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("about_screen")
  ) {
    AudioProTopBar(title = strings.about, onBack = onBack)

    LazyColumn(
      contentPadding = PaddingValues(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      item {
        Image(
          painter = painterResource(id = R.drawable.ic_audio_pro_emblem),
          contentDescription = strings.appName,
          modifier = Modifier
            .size(104.dp)
            .clip(RoundedCornerShape(26.dp))
        )
      }

      item {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = buildAnnotatedString {
              withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)) {
                append("AUDIO ")
              }
              withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)) {
                append("PRO")
              }
            },
            style = MaterialTheme.typography.headlineLarge
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = strings.appVersionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }

      item {
        Text(
          text = strings.aboutDescription,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )
      }

      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = strings.supportedFormatsTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              formats.forEach { fmt ->
                AssistChip(
                  onClick = {},
                  label = { Text(fmt, fontWeight = FontWeight.Bold) }
                )
              }
            }
          }
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = strings.offlinePrivacyNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(14.dp)
          )
        }
      }

      item {
        Text(
          text = strings.copyrightText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}
