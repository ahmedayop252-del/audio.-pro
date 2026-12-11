package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.SleepTimerState
import com.example.ui.components.AudioProTopBar
import com.example.ui.components.formatDuration
import com.example.ui.i18n.LocalStrings

@Composable
fun SleepTimerScreen(
  timerState: SleepTimerState,
  onBack: () -> Unit,
  onStartTimer: (Int) -> Unit,
  onCancelTimer: () -> Unit
) {
  val strings = LocalStrings.current
  val presetMinutes = listOf(5, 10, 15, 30, 45, 60)
  var selectedMinutes by remember { mutableIntStateOf(15) }
  var showCustomDialog by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("sleep_timer_screen")
  ) {
    AudioProTopBar(title = strings.sleepTimer, onBack = onBack)

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (timerState.isActive) {
        item {
          val progress = if (timerState.totalMillis > 0L) {
            (timerState.remainingMillis.toFloat() / timerState.totalMillis.toFloat()).coerceIn(0f, 1f)
          } else 0f

          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                CircularProgressIndicator(
                  progress = { progress },
                  modifier = Modifier.fillMaxSize(),
                  strokeWidth = 8.dp,
                  color = MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = formatDuration(timerState.remainingMillis),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    text = strings.remainingTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              Spacer(Modifier.height(16.dp))
              OutlinedButton(
                onClick = onCancelTimer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("sleep_timer_cancel_button")
              ) {
                Icon(Icons.Rounded.Cancel, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.cancelTimer, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      } else {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
              )
              Spacer(Modifier.width(12.dp))
              Text(
                text = strings.timerInactiveSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      items(presetMinutes) { mins ->
        val isSelected = selectedMinutes == mins
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { selectedMinutes = mins }
            .testTag("timer_option_$mins"),
          color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
          border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
          shape = RoundedCornerShape(16.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = strings.timerMinutesOption(mins),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
            if (isSelected) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }

      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { showCustomDialog = true }
            .testTag("timer_option_custom"),
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(16.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Rounded.AccessTime,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Text(
              text = strings.customTime,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }

      item {
        Spacer(Modifier.height(4.dp))
        Button(
          onClick = { onStartTimer(selectedMinutes) },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("sleep_timer_start_button")
        ) {
          Text(
            text = "${strings.startTimer} (${strings.timerMinutesOption(selectedMinutes)})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }

  if (showCustomDialog) {
    var customInput by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showCustomDialog = false },
      title = { Text(strings.customTime, fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = customInput,
          onValueChange = { value -> customInput = value.filter { it.isDigit() }.take(3) },
          placeholder = { Text(strings.customMinutesHint) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("timer_custom_input")
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            val mins = customInput.toIntOrNull()?.coerceIn(1, 240)
            if (mins != null) {
              selectedMinutes = mins
              onStartTimer(mins)
              showCustomDialog = false
            }
          }
        ) {
          Text(strings.startTimer)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCustomDialog = false }) { Text(strings.cancel) }
      }
    )
  }
}
