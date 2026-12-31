package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RepeatRule
import com.example.data.Task

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
  task: Task,
  onToggleComplete: () -> Unit,
  onClick: () -> Unit,
  onDelete: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val priorityColor = task.priority.accentColor()
  val isOverdue = task.isOverdue()
  var menuExpanded by remember { mutableStateOf(false) }

  val contentAlpha by
    animateFloatAsState(
      targetValue = if (task.isCompleted) 0.55f else 1f,
      animationSpec = tween(durationMillis = 220),
      label = "task_alpha",
    )
  val cardScale by
    animateFloatAsState(
      targetValue = if (task.isCompleted) 0.99f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "task_scale",
    )
  val checkScale by
    animateFloatAsState(
      targetValue = if (task.isCompleted) 1.08f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "check_scale",
    )
  val checkBg by
    animateColorAsState(
      targetValue =
        if (task.isCompleted) MaterialTheme.colorScheme.primary
        else Color.Transparent,
      animationSpec = tween(durationMillis = 180),
      label = "check_bg",
    )

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .scale(cardScale)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("task_card_${task.id}"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
      verticalAlignment = Alignment.Top,
    ) {
      // Crisp red priority indicator bar
      Box(
        modifier =
          Modifier.padding(top = 8.dp, start = 6.dp)
            .width(3.5.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(
              if (task.isCompleted) MaterialTheme.colorScheme.outline else priorityColor
            )
      )

      // Accessible 48dp touch-target animated completion checkbox
      val toggleCd = stringResource(R.string.cd_toggle_complete)
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .testTag("task_check_${task.id}")
            .semantics { contentDescription = toggleCd }
            .clickable {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onToggleComplete()
            },
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(23.dp)
              .scale(checkScale)
              .clip(CircleShape)
              .background(checkBg)
              .border(
                width = 2.dp,
                color =
                  if (task.isCompleted) MaterialTheme.colorScheme.primary
                  else priorityColor,
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          androidx.compose.animation.AnimatedVisibility(
            visible = task.isCompleted,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }

      Column(modifier = Modifier.weight(1f).alpha(contentAlpha).padding(top = 2.dp)) {
        Text(
          text = task.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        if (task.description.isNotBlank()) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = task.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TaskMetaBadge(
            icon = Icons.Rounded.CalendarToday,
            label = task.formattedDate(),
            tint = if (isOverdue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            bgColor = MaterialTheme.colorScheme.surfaceVariant,
          )

          task.formattedTime()?.let { timeLabel ->
            TaskMetaBadge(
              icon = Icons.Rounded.Schedule,
              label = timeLabel,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              bgColor = MaterialTheme.colorScheme.surfaceVariant,
            )
          }

          TaskMetaBadge(
            icon = task.category.icon(),
            label = task.category.label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            bgColor = MaterialTheme.colorScheme.surfaceVariant,
          )

          TaskMetaBadge(
            icon = null,
            label = task.priority.label,
            tint = if (task.priority.sortRank == 0) Color.White else priorityColor,
            bgColor =
              if (task.priority.sortRank == 0) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surfaceVariant,
          )

          if (task.repeatRule != RepeatRule.NONE) {
            TaskMetaBadge(
              icon = Icons.Rounded.Repeat,
              label = task.repeatRule.label,
              tint = MaterialTheme.colorScheme.secondary,
              bgColor = MaterialTheme.colorScheme.surfaceVariant,
            )
          }

          if (task.reminderEnabled && !task.isCompleted) {
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant)
                  .padding(horizontal = 6.dp, vertical = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = stringResource(R.string.cd_reminder_on),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(13.dp),
              )
            }
          }
        }
      }

      // Three-dot action menu (YouTube style)
      Box {
        IconButton(
          onClick = { menuExpanded = true },
          modifier = Modifier.testTag("task_menu_${task.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = "Task options",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }

        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false },
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
          DropdownMenuItem(
            leadingIcon = {
              Icon(
                imageVector =
                  if (task.isCompleted) Icons.Rounded.RadioButtonUnchecked
                  else Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
              )
            },
            text = {
              Text(if (task.isCompleted) "Mark pending" else "Mark completed")
            },
            onClick = {
              menuExpanded = false
              onToggleComplete()
            },
          )
          DropdownMenuItem(
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
              )
            },
            text = { Text("Edit task") },
            onClick = {
              menuExpanded = false
              onClick()
            },
            modifier = Modifier.testTag("task_edit_${task.id}"),
          )
          if (onDelete != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            DropdownMenuItem(
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              },
              text = {
                Text(
                  text = stringResource(R.string.task_delete),
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Medium,
                )
              },
              onClick = {
                menuExpanded = false
                onDelete()
              },
              modifier = Modifier.testTag("task_delete_${task.id}"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TaskMetaBadge(
  icon: ImageVector?,
  label: String,
  tint: Color,
  bgColor: Color,
) {
  Row(
    modifier =
      Modifier.clip(RoundedCornerShape(8.dp))
        .background(bgColor)
        .padding(horizontal = 8.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(12.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      maxLines = 1,
    )
  }
}
