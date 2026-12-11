package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.model.EqualizerPreset
import com.example.model.EqualizerUiState
import com.example.ui.components.AudioProTopBar
import com.example.ui.i18n.LocalStrings
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerScreen(
  eqState: EqualizerUiState,
  builtInPresets: List<EqualizerPreset>,
  onBack: () -> Unit,
  onToggleEnabled: (Boolean) -> Unit,
  onBandLevelChange: (Int, Int) -> Unit,
  onApplyPreset: (EqualizerPreset) -> Unit,
  onToggleBassBoost: (Boolean) -> Unit,
  onBassStrengthChange: (Int) -> Unit,
  onSaveCustomPreset: (String) -> Unit,
  onDeleteCustomPreset: (Long) -> Unit
) {
  val strings = LocalStrings.current
  var showSavePresetDialog by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("equalizer_screen")
  ) {
    AudioProTopBar(
      title = strings.equalizer,
      onBack = onBack,
      actions = {
        Switch(
          checked = eqState.isEnabled,
          onCheckedChange = onToggleEnabled,
          modifier = Modifier
            .padding(end = 12.dp)
            .testTag("eq_master_switch")
        )
      }
    )

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      if (!eqState.isSupported) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = strings.eqUnsupportedNotice,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp)
            )
          }
        }
      }

      // Vertical Band Sliders Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = strings.eqMasterToggle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = eqState.activePresetName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
              )
            }

            Spacer(Modifier.height(16.dp))

            val minMb = eqState.minLevelMb.toFloat()
            val maxMb = eqState.maxLevelMb.toFloat().coerceAtLeast(minMb + 100f)

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically
            ) {
              eqState.bandLevelsMb.forEachIndexed { index, levelMb ->
                val freqHz = eqState.centerFreqsHz.getOrElse(index) { 1000 }
                val freqLabel = if (freqHz >= 1000) {
                  val khz = freqHz / 1000f
                  if (khz % 1f == 0f) "${khz.toInt()}kHz" else String.format(Locale.US, "%.1fkHz", khz)
                } else {
                  "${freqHz}Hz"
                }
                val dbValue = (levelMb / 100f).roundToInt()
                val dbText = if (dbValue > 0) "+${dbValue}dB" else "${dbValue}dB"

                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.weight(1f)
                ) {
                  Text(
                    text = dbText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (eqState.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                  )
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                  ) {
                    Slider(
                      value = levelMb.toFloat(),
                      onValueChange = { newVal ->
                        onBandLevelChange(index, newVal.roundToInt())
                      },
                      valueRange = minMb..maxMb,
                      enabled = eqState.isEnabled,
                      colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                      ),
                      modifier = Modifier
                        .graphicsLayer {
                          rotationZ = 270f
                          transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                        .layout { measurable, constraints ->
                          val placeable = measurable.measure(
                            Constraints(
                              minWidth = constraints.minHeight,
                              maxWidth = constraints.maxHeight,
                              minHeight = constraints.minWidth,
                              maxHeight = constraints.maxHeight
                            )
                          )
                          layout(placeable.height, placeable.width) {
                            placeable.place(
                              x = -(placeable.width - placeable.height) / 2,
                              y = -(placeable.height - placeable.width) / 2
                            )
                          }
                        }
                        .width(150.dp)
                        .testTag("eq_band_slider_$index")
                    )
                  }
                  Text(
                    text = freqLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
          }
        }
      }

      // Bass Boost Card
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Equalizer,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                  text = strings.bassBoost,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold
                )
              }
              Switch(
                checked = eqState.bassBoostEnabled,
                onCheckedChange = onToggleBassBoost,
                enabled = eqState.isEnabled,
                modifier = Modifier.testTag("eq_bass_switch")
              )
            }
            Spacer(Modifier.height(8.dp))
            Slider(
              value = eqState.bassBoostStrength.toFloat(),
              onValueChange = { onBassStrengthChange(it.roundToInt()) },
              valueRange = 0f..1000f,
              enabled = eqState.isEnabled && eqState.bassBoostEnabled,
              colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("eq_bass_slider")
            )
          }
        }
      }

      // Built-in Presets
      item {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = strings.presets,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Spacer(Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            builtInPresets.forEach { preset ->
              val selected = eqState.activePresetName == preset.name
              FilterChip(
                selected = selected,
                onClick = { onApplyPreset(preset) },
                label = { Text(preset.name, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("eq_preset_${preset.name}")
              )
            }
          }
        }
      }

      // Save Custom Preset Button + List
      item {
        Button(
          onClick = { showSavePresetDialog = true },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("eq_save_custom_button")
        ) {
          Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(strings.savePreset, fontWeight = FontWeight.Bold)
        }
      }

      if (eqState.customPresets.isNotEmpty()) {
        item {
          Text(
            text = strings.customPresets,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
        }
        items(eqState.customPresets.size) { idx ->
          val preset = eqState.customPresets[idx]
          val selected = eqState.activePresetName == preset.name
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onApplyPreset(preset) },
            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(14.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
              )
              IconButton(onClick = { onDeleteCustomPreset(preset.id) }) {
                Icon(Icons.Rounded.Delete, contentDescription = strings.delete)
              }
            }
          }
        }
      }
    }
  }

  if (showSavePresetDialog) {
    var presetName by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSavePresetDialog = false },
      title = { Text(strings.savePreset, fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = presetName,
          onValueChange = { presetName = it },
          placeholder = { Text(strings.presetNameHint) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("eq_custom_name_input")
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (presetName.isNotBlank()) {
              onSaveCustomPreset(presetName.trim())
              showSavePresetDialog = false
            }
          }
        ) {
          Text(strings.save)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSavePresetDialog = false }) { Text(strings.cancel) }
      }
    )
  }
}
