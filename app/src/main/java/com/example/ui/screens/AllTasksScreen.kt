package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Task
import com.example.data.TaskCategory
import com.example.data.TaskFilter
import com.example.data.TaskSort
import com.example.ui.TasksUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TaskCard
import com.example.ui.components.icon

@Composable
fun AllTasksScreen(
  uiState: TasksUiState,
  onFilterChange: (TaskFilter) -> Unit,
  onCategoryChange: (TaskCategory?) -> Unit,
  onSortChange: (TaskSort) -> Unit,
  onSearchChange: (String) -> Unit,
  onToggleTask: (Task) -> Unit,
  onEditTask: (Task) -> Unit,
  onDeleteTask: (Task) -> Unit,
  onAddTaskClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var sortMenuExpanded by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize().testTag("all_tasks_screen")) {
    // Solid YouTube-style search pill + sort icon
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchChange,
        placeholder = {
          Text(
            text = stringResource(R.string.search_tasks_hint),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchChange("") },
              modifier = Modifier.testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
          ),
        modifier = Modifier.weight(1f).testTag("search_tasks_input"),
      )

      Box {
        IconButton(
          onClick = { sortMenuExpanded = true },
          modifier = Modifier.testTag("sort_tasks_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Sort,
            contentDescription = stringResource(R.string.sort_label),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
        DropdownMenu(
          expanded = sortMenuExpanded,
          onDismissRequest = { sortMenuExpanded = false },
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
          TaskSort.entries.forEach { sort ->
            DropdownMenuItem(
              text = { Text(sort.label) },
              trailingIcon = {
                if (uiState.sortOrder == sort) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              },
              onClick = {
                onSortChange(sort)
                sortMenuExpanded = false
              },
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Primary filter chips (All, Today, Upcoming, Pending, Completed)
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(TaskFilter.entries) { filter ->
        val selected = uiState.filter == filter
        val count =
          when (filter) {
            TaskFilter.ALL -> uiState.totalCount
            TaskFilter.TODAY -> uiState.todayTasks.size
            TaskFilter.UPCOMING -> uiState.upcomingTasks.size
            TaskFilter.PENDING -> uiState.pendingCount
            TaskFilter.COMPLETED -> uiState.completedCount
          }
        Surface(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onFilterChange(filter) }
              .testTag("filter_chip_${filter.name.lowercase()}"),
          shape = RoundedCornerShape(10.dp),
          color =
            if (selected) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = "${filter.label} ($count)",
            style = MaterialTheme.typography.labelLarge,
            color =
              if (selected) MaterialTheme.colorScheme.background
              else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Category filter row
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(TaskCategory.entries) { category ->
        val selected = uiState.selectedCategory == category
        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
              )
              .clickable { onCategoryChange(category) }
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .testTag("category_chip_${category.name.lowercase()}"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = category.icon(),
            contentDescription = null,
            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = category.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (uiState.filteredTasks.isEmpty()) {
      val (emptyTitle, emptySubtitle) =
        when {
          uiState.searchQuery.isNotBlank() ->
            "No matching tasks" to "Try a different keyword or clear the category filter."
          uiState.filter == TaskFilter.COMPLETED ->
            "No completed tasks yet" to "Check off tasks as you finish them to build momentum."
          uiState.filter == TaskFilter.TODAY ->
            "Nothing due today" to "Enjoy a clear schedule or add a task for today."
          uiState.filter == TaskFilter.UPCOMING ->
            "No upcoming tasks" to "Schedule future tasks with dates and reminders."
          else ->
            "Your task list is clear" to "Add your first task with priorities, categories, and reminders."
        }
      Box(modifier = Modifier.fillMaxSize().padding(bottom = 72.dp), contentAlignment = Alignment.Center) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        ) {
          EmptyStateView(
            title = emptyTitle,
            subtitle = emptySubtitle,
            actionLabel =
              if (uiState.searchQuery.isBlank()) stringResource(R.string.fab_add_task) else null,
            onAction = if (uiState.searchQuery.isBlank()) onAddTaskClick else null,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = uiState.filteredTasks, key = { it.id }) { task ->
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
}
