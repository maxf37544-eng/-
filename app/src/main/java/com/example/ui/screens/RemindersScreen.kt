package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ReminderEntry
import com.example.data.ReminderRepeat
import com.example.notifications.ReminderScheduler
import com.example.ui.ReminderEditorState
import com.example.ui.RemindersViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun RemindersScreen(
  viewModel: RemindersViewModel,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val editorState by viewModel.editorState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val reminderSetMsg = stringResource(R.string.msg_reminder_set)
  val permissionDeniedMsg = stringResource(R.string.msg_notification_denied)

  val notificationPermLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
      if (!granted) {
        scope.launch { snackbarHostState.showSnackbar(permissionDeniedMsg) }
      }
    }

  fun requestNotificationPermissionIfNeeded() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      if (!granted) {
        notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  BackHandler(enabled = editorState != null) {
    viewModel.closeEditor()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Text(
              text = stringResource(R.string.reminders_title),
              style = MaterialTheme.typography.titleLarge,
              modifier = Modifier.weight(1f),
            )
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(999.dp),
            ) {
              Text(
                text = "${uiState.upcomingCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.testTag("reminders_theme_toggle"),
            ) {
              Icon(
                imageVector =
                  if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription =
                  stringResource(if (isDarkTheme) R.string.theme_light else R.string.theme_dark),
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
      }
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          requestNotificationPermissionIfNeeded()
          viewModel.openNewReminder()
        },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(16.dp),
        icon = { Icon(Icons.Outlined.AlarmAdd, contentDescription = null) },
        text = { Text(stringResource(R.string.action_add_reminder)) },
        modifier = Modifier.testTag("add_reminder_fab"),
      )
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      if (uiState.upcomingReminders.isEmpty() && uiState.completedReminders.isEmpty()) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                  Brush.radialGradient(
                    listOf(
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.04f),
                    )
                  )
                ),
          ) {
            Icon(
              imageVector = Icons.Outlined.NotificationsActive,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.reminders_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.reminders_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        ) {
          if (uiState.upcomingReminders.isNotEmpty()) {
            item(key = "header_upcoming") {
              Text(
                text = "${stringResource(R.string.reminders_upcoming)} (${uiState.upcomingCount})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            items(items = uiState.upcomingReminders, key = { it.id }) { rem ->
              ReminderItemCard(
                reminder = rem,
                onClick = { viewModel.openEditReminder(rem) },
                onToggleCompleted = {
                  viewModel.toggleCompleted(rem) { updated ->
                    ReminderScheduler.schedule(context, updated)
                  }
                },
                onDelete = {
                  viewModel.deleteReminder(rem.id) { id ->
                    ReminderScheduler.cancel(context, id)
                  }
                },
              )
            }
          }

          if (uiState.completedReminders.isNotEmpty()) {
            item(key = "header_completed") {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${stringResource(R.string.reminders_completed)} (${uiState.completedCount})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            items(items = uiState.completedReminders, key = { it.id }) { rem ->
              ReminderItemCard(
                reminder = rem,
                onClick = { viewModel.openEditReminder(rem) },
                onToggleCompleted = {
                  viewModel.toggleCompleted(rem) { updated ->
                    ReminderScheduler.schedule(context, updated)
                  }
                },
                onDelete = {
                  viewModel.deleteReminder(rem.id) { id ->
                    ReminderScheduler.cancel(context, id)
                  }
                },
              )
            }
          }
        }
      }
    }
  }

  editorState?.let { state ->
    ReminderEditorDialog(
      state = state,
      onUpdate = viewModel::updateEditor,
      onSave = {
        requestNotificationPermissionIfNeeded()
        viewModel.saveReminder { saved ->
          ReminderScheduler.schedule(context, saved)
          scope.launch { snackbarHostState.showSnackbar(reminderSetMsg) }
        }
      },
      onDelete = {
        state.editingId?.let { id ->
          viewModel.deleteReminder(id) { cancelledId ->
            ReminderScheduler.cancel(context, cancelledId)
          }
        }
      },
      onDismiss = viewModel::closeEditor,
    )
  }
}

@Composable
private fun ReminderItemCard(
  reminder: ReminderEntry,
  onClick: () -> Unit,
  onToggleCompleted: () -> Unit,
  onDelete: () -> Unit,
) {
  val isOverdue = !reminder.completed && reminder.triggerAtEpochMs < System.currentTimeMillis()
  val formattedDateTime = remember(reminder.triggerAtEpochMs) {
    SimpleDateFormat("d MMM, yyyy • h:mm a", Locale.forLanguageTag("bn-BD"))
      .format(Date(reminder.triggerAtEpochMs))
  }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.outline,
      ),
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("reminder_card_${reminder.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
      Checkbox(
        checked = reminder.completed,
        onCheckedChange = { onToggleCompleted() },
        modifier = Modifier.testTag("reminder_check_${reminder.id}"),
      )

      Spacer(modifier = Modifier.width(6.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = reminder.title,
          style =
            MaterialTheme.typography.titleMedium.copy(
              textDecoration = if (reminder.completed) TextDecoration.LineThrough else null
            ),
          color =
            MaterialTheme.colorScheme.onSurface.copy(
              alpha = if (reminder.completed) 0.55f else 1f
            ),
        )
        if (reminder.details.isNotBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = reminder.details,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color =
              if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
              else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(6.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Alarm,
                contentDescription = null,
                tint =
                  if (isOverdue) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = formattedDateTime,
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (isOverdue) MaterialTheme.colorScheme.error
                  else MaterialTheme.colorScheme.primary,
              )
            }
          }

          if (reminder.repeat != ReminderRepeat.ONCE) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Repeat,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = repeatLabel(reminder.repeat),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.action_delete),
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
private fun repeatLabel(repeat: ReminderRepeat): String =
  when (repeat) {
    ReminderRepeat.ONCE -> stringResource(R.string.repeat_once)
    ReminderRepeat.DAILY -> stringResource(R.string.repeat_daily)
    ReminderRepeat.WEEKLY -> stringResource(R.string.repeat_weekly)
    ReminderRepeat.MONTHLY -> stringResource(R.string.repeat_monthly)
  }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReminderEditorDialog(
  state: ReminderEditorState,
  onUpdate: ((ReminderEditorState) -> ReminderEditorState) -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
) {
  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  val dateText = remember(state.triggerAtEpochMs) {
    SimpleDateFormat("d MMM, yyyy", Locale.forLanguageTag("bn-BD"))
      .format(Date(state.triggerAtEpochMs))
  }
  val timeText = remember(state.triggerAtEpochMs) {
    SimpleDateFormat("h:mm a", Locale.forLanguageTag("bn-BD"))
      .format(Date(state.triggerAtEpochMs))
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(18.dp),
      ) {
        Text(
          text = stringResource(R.string.action_add_reminder),
          style = MaterialTheme.typography.titleLarge,
        )

        OutlinedTextField(
          value = state.title,
          onValueChange = { v -> onUpdate { it.copy(title = v) } },
          label = { Text(stringResource(R.string.reminder_title_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("reminder_title_input"),
        )

        OutlinedTextField(
          value = state.details,
          onValueChange = { v -> onUpdate { it.copy(details = v) } },
          label = { Text(stringResource(R.string.reminder_note_hint)) },
          singleLine = false,
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("reminder_details_input"),
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedButton(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).testTag("reminder_date_button"),
          ) {
            Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(dateText, style = MaterialTheme.typography.labelMedium)
          }
          OutlinedButton(
            onClick = { showTimePicker = true },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).testTag("reminder_time_button"),
          ) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(timeText, style = MaterialTheme.typography.labelMedium)
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.reminder_repeat_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ReminderRepeat.entries.forEach { repeatOption ->
              FilterChip(
                selected = state.repeat == repeatOption,
                onClick = { onUpdate { it.copy(repeat = repeatOption) } },
                label = { Text(repeatLabel(repeatOption)) },
              )
            }
          }
        }

        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (state.editingId != null) {
            TextButton(onClick = onDelete) {
              Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }
          Row {
            TextButton(onClick = onDismiss) {
              Text(stringResource(R.string.action_cancel))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onSave,
              modifier = Modifier.testTag("reminder_save_button"),
            ) {
              Text(stringResource(R.string.action_save))
            }
          }
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.triggerAtEpochMs)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            val selectedUtc = datePickerState.selectedDateMillis
            if (selectedUtc != null) {
              val oldCal = Calendar.getInstance().apply { timeInMillis = state.triggerAtEpochMs }
              val utcCal =
                Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                  timeInMillis = selectedUtc
                }
              oldCal.set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
              )
              onUpdate { it.copy(triggerAtEpochMs = oldCal.timeInMillis) }
            }
            showDatePicker = false
          }
        ) {
          Text(stringResource(R.string.action_save))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val cal = Calendar.getInstance().apply { timeInMillis = state.triggerAtEpochMs }
    val timePickerState =
      rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = false,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text(stringResource(R.string.reminder_pick_time)) },
      text = { TimePicker(state = timePickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            val updatedCal =
              Calendar.getInstance().apply {
                timeInMillis = state.triggerAtEpochMs
                set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                set(Calendar.MINUTE, timePickerState.minute)
                set(Calendar.SECOND, 0)
              }
            onUpdate { it.copy(triggerAtEpochMs = updatedCal.timeInMillis) }
            showTimePicker = false
          }
        ) {
          Text(stringResource(R.string.action_save))
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }
}
