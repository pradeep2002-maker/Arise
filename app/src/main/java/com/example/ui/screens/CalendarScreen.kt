package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Task
import com.example.ui.TasksUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TaskCard
import com.example.ui.components.accentColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
  uiState: TasksUiState,
  onSelectDate: (LocalDate) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToToday: () -> Unit,
  onToggleTask: (Task) -> Unit,
  onEditTask: (Task) -> Unit,
  onDeleteTask: (Task) -> Unit,
  onAddTaskForDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val monthTitle =
    remember(uiState.calendarMonth) {
      uiState.calendarMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }
  val selectedDateTitle =
    remember(uiState.selectedDate, uiState.today) {
      when (uiState.selectedDate) {
        uiState.today ->
          "Today · ${uiState.selectedDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
        else ->
          uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
      }
    }

  val daysOfWeek =
    remember {
      listOf(
        DayOfWeek.SUNDAY,
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
      )
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("calendar_screen"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = onPreviousMonth,
              modifier = Modifier.testTag("calendar_prev_month"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_previous_month),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }

            Text(
              text = monthTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
            )

            IconButton(
              onClick = onNextMonth,
              modifier = Modifier.testTag("calendar_next_month"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_next_month),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          if (uiState.calendarMonth != YearMonth.from(uiState.today) || uiState.selectedDate != uiState.today) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
              TextButton(
                onClick = onJumpToToday,
                modifier = Modifier.testTag("calendar_today_button"),
              ) {
                Text(
                  text = stringResource(R.string.calendar_today_button),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(10.dp))

          Row(modifier = Modifier.fillMaxWidth()) {
            daysOfWeek.forEach { dayOfWeek ->
              Text(
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          AnimatedContent(
            targetState = uiState.calendarMonth,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "calendar_month_grid",
          ) { month ->
            val cells = remember(month) { buildMonthGrid(month) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                  week.forEach { date ->
                    if (date == null) {
                      Box(modifier = Modifier.weight(1f).height(48.dp))
                    } else {
                      val dayTasks = uiState.tasksByDate[date].orEmpty()
                      CalendarDayCell(
                        date = date,
                        isSelected = date == uiState.selectedDate,
                        isToday = date == uiState.today,
                        tasks = dayTasks,
                        onClick = { onSelectDate(date) },
                        modifier = Modifier.weight(1f),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = selectedDateTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              when (val count = uiState.tasksForSelectedDate.size) {
                0 -> "No tasks scheduled"
                1 -> "1 task scheduled"
                else -> "$count tasks scheduled"
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Button(
          onClick = { onAddTaskForDate(uiState.selectedDate) },
          shape = RoundedCornerShape(24.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = Color.White,
            ),
          modifier = Modifier.testTag("calendar_add_for_date_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(4.dp))
          Text(stringResource(R.string.calendar_add_for_date))
        }
      }
    }

    if (uiState.tasksForSelectedDate.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          EmptyStateView(
            title = stringResource(R.string.calendar_no_tasks_date),
            subtitle = "Tap \"Add task\" to schedule something for this date.",
            showIllustration = false,
          )
        }
      }
    } else {
      items(items = uiState.tasksForSelectedDate, key = { it.id }) { task ->
        TaskCard(
          task = task,
          onToggleComplete = { onToggleTask(task) },
          onClick = { onEditTask(task) },
          onDelete = { onDeleteTask(task) },
          modifier = Modifier.animateItem(),
        )
      }
    }
  }
}

@Composable
private fun CalendarDayCell(
  date: LocalDate,
  isSelected: Boolean,
  isToday: Boolean,
  tasks: List<Task>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val textColor =
    when {
      isSelected -> Color.White
      isToday -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.onSurface
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .testTag("calendar_day_${date}"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier =
          Modifier.size(32.dp)
            .clip(CircleShape)
            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .then(
              if (isToday && !isSelected) {
                Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
              } else {
                Modifier
              }
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = date.dayOfMonth.toString(),
          style = MaterialTheme.typography.bodyMedium,
          color = textColor,
          fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
        )
      }

      Spacer(modifier = Modifier.height(2.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.height(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        tasks.take(3).forEach { task ->
          val dotColor =
            if (isSelected) Color.White
            else if (task.isCompleted) MaterialTheme.colorScheme.outline
            else task.priority.accentColor()
          Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(dotColor))
        }
      }
    }
  }
}

private fun buildMonthGrid(month: YearMonth): List<LocalDate?> {
  val firstDayOfMonth = month.atDay(1)
  val leadingEmpty = firstDayOfMonth.dayOfWeek.value % 7
  val daysInMonth = month.lengthOfMonth()
  val result = mutableListOf<LocalDate?>()
  repeat(leadingEmpty) { result.add(null) }
  for (day in 1..daysInMonth) {
    result.add(month.atDay(day))
  }
  while (result.size % 7 != 0) {
    result.add(null)
  }
  return result
}
