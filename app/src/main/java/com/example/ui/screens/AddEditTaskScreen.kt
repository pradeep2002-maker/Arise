package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RepeatRule
import com.example.data.Task
import com.example.data.TaskCategory
import com.example.data.TaskPriority
import com.example.data.epochMillisToLocalDate
import com.example.data.localDateToUtcEpochMillis
import com.example.notifications.NotificationHelper
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskScreen(
  existingTask: Task?,
  initialDate: LocalDate,
  onNavigateBack: () -> Unit,
  onSave: (
    title: String,
    description: String,
    category: TaskCategory,
    priority: TaskPriority,
    dueDate: LocalDate,
    dueTime: LocalTime?,
    repeatRule: RepeatRule,
    reminderEnabled: Boolean,
  ) -> Unit,
  onDelete: ((Task) -> Unit)? = null,
) {
  val context = LocalContext.current

  var title by remember(existingTask) { mutableStateOf(existingTask?.title ?: "") }
  var description by remember(existingTask) { mutableStateOf(existingTask?.description ?: "") }
  var category by remember(existingTask) { mutableStateOf(existingTask?.category ?: TaskCategory.PERSONAL) }
  var priority by remember(existingTask) { mutableStateOf(existingTask?.priority ?: TaskPriority.MEDIUM) }
  var dueDate by remember(existingTask, initialDate) { mutableStateOf(existingTask?.dueDate ?: initialDate) }
  var dueTime by remember(existingTask) { mutableStateOf(existingTask?.dueTime) }
  var repeatRule by remember(existingTask) { mutableStateOf(existingTask?.repeatRule ?: RepeatRule.NONE) }
  var reminderEnabled by remember(existingTask) { mutableStateOf(existingTask?.reminderEnabled ?: false) }

  var titleError by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        reminderEnabled = true
        if (dueTime == null) dueTime = LocalTime.of(9, 0)
      }
    }

  val saveInteraction = remember { MutableInteractionSource() }
  val savePressed by saveInteraction.collectIsPressedAsState()
  val saveScale by
    animateFloatAsState(
      targetValue = if (savePressed) 0.97f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "save_btn_scale",
    )

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Column {
        TopAppBar(
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("editor_close_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = MaterialTheme.colorScheme.onBackground,
              )
            }
          },
          title = {
            Text(
              text =
                if (existingTask == null) stringResource(R.string.task_add_title)
                else stringResource(R.string.task_edit_title),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
          },
          actions = {
            if (existingTask != null && onDelete != null) {
              IconButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.testTag("editor_delete_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = stringResource(R.string.cd_delete_task),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
      ) {
        Column(modifier = Modifier.navigationBarsPadding().imePadding()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Button(
              onClick = {
                if (title.isBlank()) {
                  titleError = true
                } else {
                  onSave(
                    title,
                    description,
                    category,
                    priority,
                    dueDate,
                    dueTime,
                    repeatRule,
                    reminderEnabled,
                  )
                }
              },
              interactionSource = saveInteraction,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = Color.White,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .height(52.dp)
                  .scale(saveScale)
                  .testTag("save_task_button"),
            ) {
              Text(
                text =
                  if (existingTask == null) stringResource(R.string.task_save)
                  else stringResource(R.string.task_update),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // Title & Description Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          OutlinedTextField(
            value = title,
            onValueChange = {
              title = it
              if (titleError && it.isNotBlank()) titleError = false
            },
            label = { Text(stringResource(R.string.task_title_label)) },
            placeholder = { Text(stringResource(R.string.task_title_placeholder)) },
            isError = titleError,
            supportingText =
              if (titleError) {
                { Text(stringResource(R.string.task_title_error)) }
              } else {
                null
              },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
              ),
            modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
          )

          OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(stringResource(R.string.task_description_label)) },
            placeholder = { Text(stringResource(R.string.task_description_placeholder)) },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
              ),
            modifier = Modifier.fillMaxWidth().testTag("task_description_input"),
          )
        }
      }

      // Date & Time Section
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = stringResource(R.string.task_schedule_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { showDatePicker = true }
                  .testTag("editor_date_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CalendarToday,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = dueDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { showTimePicker = true }
                  .testTag("editor_time_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text =
                    dueTime?.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
                      ?: stringResource(R.string.task_no_time),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }
          }

          if (dueTime != null && !reminderEnabled) {
            TextButton(onClick = { dueTime = null }) {
              Text("Clear time", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }

      // Priority Selection
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = stringResource(R.string.task_priority_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TaskPriority.entries.forEach { pri ->
              val selected = priority == pri
              val color = pri.accentColor()
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      if (selected) {
                        if (pri == TaskPriority.LOW) MaterialTheme.colorScheme.onSurface
                        else color
                      } else {
                        MaterialTheme.colorScheme.surfaceVariant
                      }
                    )
                    .clickable { priority = pri }
                    .padding(vertical = 11.dp)
                    .testTag("editor_priority_${pri.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = pri.label,
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (selected) {
                      if (pri == TaskPriority.LOW) MaterialTheme.colorScheme.background
                      else Color.White
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Category Selection
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = stringResource(R.string.task_category_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TaskCategory.entries.forEach { cat ->
              val selected = category == cat
              Row(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      if (selected) MaterialTheme.colorScheme.onBackground
                      else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { category = cat }
                    .padding(horizontal = 13.dp, vertical = 10.dp)
                    .testTag("editor_category_${cat.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = cat.icon(),
                  contentDescription = null,
                  tint =
                    if (selected) MaterialTheme.colorScheme.background
                    else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = cat.label,
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (selected) MaterialTheme.colorScheme.background
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // Repeat & Reminder Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Repeat,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.task_repeat_label),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            RepeatRule.entries.forEach { rule ->
              val selected = repeatRule == rule
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { repeatRule = rule }
                    .padding(horizontal = 12.dp, vertical = 9.dp)
                    .testTag("editor_repeat_${rule.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = rule.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable {
                  val next = !reminderEnabled
                  if (next && !NotificationHelper.hasNotificationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  } else {
                    reminderEnabled = next
                    if (next && dueTime == null) dueTime = LocalTime.of(9, 0)
                  }
                }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint =
                if (reminderEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.task_reminder_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.task_reminder_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = reminderEnabled,
              onCheckedChange = { checked ->
                if (checked && !NotificationHelper.hasNotificationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                  notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                  reminderEnabled = checked
                  if (checked && dueTime == null) dueTime = LocalTime.of(9, 0)
                }
              },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.testTag("editor_reminder_switch"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(initialSelectedDateMillis = localDateToUtcEpochMillis(dueDate))
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      shape = RoundedCornerShape(16.dp),
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { dueDate = epochMillisToLocalDate(it) }
            showDatePicker = false
          }
        ) {
          Text("OK", color = MaterialTheme.colorScheme.primary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.task_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val initialTime = dueTime ?: LocalTime.of(9, 0)
    val timePickerState =
      rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = false,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      shape = RoundedCornerShape(16.dp),
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(stringResource(R.string.task_time_label)) },
      text = { TimePicker(state = timePickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            dueTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
            showTimePicker = false
          }
        ) {
          Text("OK", color = MaterialTheme.colorScheme.primary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) {
          Text(stringResource(R.string.task_cancel))
        }
      },
    )
  }

  if (showDeleteConfirm && existingTask != null && onDelete != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      shape = RoundedCornerShape(16.dp),
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(stringResource(R.string.task_delete_title)) },
      text = { Text(stringResource(R.string.task_delete_message)) },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteConfirm = false
            onDelete(existingTask)
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.testTag("confirm_delete_task_button"),
        ) {
          Text(stringResource(R.string.task_delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text(stringResource(R.string.task_cancel))
        }
      },
    )
  }
}
