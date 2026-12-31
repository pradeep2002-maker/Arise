package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Task
import com.example.data.TaskCategory
import com.example.data.TaskFilter
import com.example.ui.TasksUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TaskCard
import com.example.ui.components.icon
import com.example.ui.theme.LocalTaskAccents
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
  uiState: TasksUiState,
  onToggleTask: (Task) -> Unit,
  onEditTask: (Task) -> Unit,
  onDeleteTask: (Task) -> Unit,
  onAddTaskClick: () -> Unit,
  onNavigateToFilter: (TaskFilter) -> Unit,
  onNavigateToCategory: (TaskCategory) -> Unit,
  onNavigateToSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hour = remember { LocalTime.now().hour }
  val greetingBase =
    when {
      hour < 12 -> stringResource(R.string.greeting_morning)
      hour < 17 -> stringResource(R.string.greeting_afternoon)
      else -> stringResource(R.string.greeting_evening)
    }
  val displayName = uiState.preferences.displayName.trim()
  val greeting = if (displayName.isNotEmpty()) "$greetingBase, $displayName" else greetingBase
  val formattedDate =
    remember(uiState.today) {
      uiState.today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
    }
  val accents = LocalTaskAccents.current
  val animatedProgress by
    animateFloatAsState(
      targetValue = uiState.todayProgress.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
      label = "yt_daily_progress",
    )
  val progressPercent = (animatedProgress * 100).toInt()
  val recentlyAdded =
    remember(uiState.allTasks) {
      uiState.allTasks.sortedByDescending { it.createdAt }.take(6)
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("dashboard_screen"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Category shortcuts row (YouTube-style pill chips right below top app bar)
    item(key = "category_shortcuts") {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          Surface(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigateToFilter(TaskFilter.ALL) }
                .testTag("category_chip_shortcut_all"),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.onBackground,
          ) {
            Text(
              text = "All",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.background,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }
        items(TaskCategory.entries) { category ->
          val count = uiState.categoryCounts[category] ?: 0
          Surface(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigateToCategory(category) }
                .testTag("category_card_${category.name.lowercase()}"),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = category.icon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = if (count > 0) "${category.label} · $count" else category.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    // Greeting & Today's Date
    item(key = "greeting_header") {
      Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(
          text = greeting,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = formattedDate,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Large Task Progress Section (solid #1C1C1C card, 16dp corners, #FF0033 bar)
    item(key = "progress_section") {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "Task progress",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (uiState.todayTasks.isNotEmpty()) {
                    "${uiState.todayCompletedCount} of ${uiState.todayTasks.size} today's tasks done"
                  } else {
                    "${uiState.completedCount} of ${uiState.totalCount} total tasks done"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          LinearProgressIndicator(
            progress = { animatedProgress },
            modifier =
              Modifier.fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .testTag("daily_progress_bar"),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                when {
                  uiState.totalCount == 0 -> "Create your first task to start tracking"
                  uiState.pendingCount == 0 -> "All tasks completed!"
                  else -> "${uiState.pendingCount} pending tasks remaining"
                },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.todayTasks.isNotEmpty()) {
              Text(
                text = "TODAY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    // Completed & Pending (+ Total) statistics cards
    item(key = "stats_row") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        YtStatCard(
          label = stringResource(R.string.dashboard_total),
          value = uiState.totalCount.toString(),
          icon = Icons.Rounded.FormatListBulleted,
          iconTint = MaterialTheme.colorScheme.onSurface,
          onClick = { onNavigateToFilter(TaskFilter.ALL) },
          modifier = Modifier.weight(1f).testTag("stat_total_card"),
        )
        YtStatCard(
          label = stringResource(R.string.dashboard_completed),
          value = uiState.completedCount.toString(),
          icon = Icons.Rounded.CheckCircle,
          iconTint = accents.success,
          onClick = { onNavigateToFilter(TaskFilter.COMPLETED) },
          modifier = Modifier.weight(1f).testTag("stat_completed_card"),
        )
        YtStatCard(
          label = stringResource(R.string.dashboard_pending),
          value = uiState.pendingCount.toString(),
          icon = Icons.Rounded.PendingActions,
          iconTint = MaterialTheme.colorScheme.primary,
          onClick = { onNavigateToFilter(TaskFilter.PENDING) },
          modifier = Modifier.weight(1f).testTag("stat_pending_card"),
        )
      }
    }

    // Recently added tasks header
    item(key = "recent_header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Recently added",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          fontWeight = FontWeight.Bold,
        )
        TextButton(
          onClick = { onNavigateToFilter(TaskFilter.ALL) },
          modifier = Modifier.testTag("see_all_today_button"),
        ) {
          Text(
            text = stringResource(R.string.dashboard_see_all),
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }

    if (recentlyAdded.isEmpty()) {
      item(key = "empty_recent") {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          EmptyStateView(
            title = "No tasks yet",
            subtitle = "Tap \"Add task\" to schedule your first task with priorities and reminders.",
            actionLabel = stringResource(R.string.fab_add_task),
            onAction = onAddTaskClick,
          )
        }
      }
    } else {
      items(items = recentlyAdded, key = { it.id }) { task ->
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
private fun YtStatCard(
  label: String,
  value: String,
  icon: ImageVector,
  iconTint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
