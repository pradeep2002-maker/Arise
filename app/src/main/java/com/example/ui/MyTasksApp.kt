package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.Task
import com.example.data.TaskFilter
import com.example.ui.screens.AddEditTaskScreen
import com.example.ui.screens.AllTasksScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import java.time.LocalDate

private const val ROUTE_TASK_EDITOR = "task_editor"

sealed class AppDestination(
  val route: String,
  val labelRes: Int,
  val titleRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  data object Home :
    AppDestination(
      route = "home",
      labelRes = R.string.nav_home,
      titleRes = R.string.app_name,
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
    )

  data object Calendar :
    AppDestination(
      route = "calendar",
      labelRes = R.string.nav_calendar,
      titleRes = R.string.nav_calendar,
      selectedIcon = Icons.Rounded.CalendarMonth,
      unselectedIcon = Icons.Outlined.CalendarMonth,
    )

  data object AllTasks :
    AppDestination(
      route = "all_tasks",
      labelRes = R.string.nav_all_tasks,
      titleRes = R.string.title_all_tasks,
      selectedIcon = Icons.Rounded.Checklist,
      unselectedIcon = Icons.Outlined.Checklist,
    )

  data object Settings :
    AppDestination(
      route = "settings",
      labelRes = R.string.nav_settings,
      titleRes = R.string.nav_settings,
      selectedIcon = Icons.Rounded.Settings,
      unselectedIcon = Icons.Outlined.Settings,
    )

  companion object {
    val bottomDestinations: List<AppDestination> by lazy {
      listOf(Home, Calendar, AllTasks, Settings)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTasksApp(viewModel: TaskViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val pendingTaskId by viewModel.editingTaskId.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: AppDestination.Home.route
  val isEditorOpen = currentRoute == ROUTE_TASK_EDITOR
  val currentDestination =
    AppDestination.bottomDestinations.find { it.route == currentRoute } ?: AppDestination.Home

  val snackbarHostState = remember { SnackbarHostState() }
  var editingTask by remember { mutableStateOf<Task?>(null) }
  var editorInitialDate by remember { mutableStateOf(LocalDate.now()) }

  fun openTaskEditor(task: Task?, date: LocalDate = LocalDate.now()) {
    editingTask = task
    editorInitialDate = date
    navController.navigate(ROUTE_TASK_EDITOR) { launchSingleTop = true }
  }

  LaunchedEffect(pendingTaskId, uiState.allTasks) {
    val id = pendingTaskId
    if (id != null && id > 0L) {
      val match = uiState.allTasks.find { it.id == id }
      if (match != null) {
        openTaskEditor(match, match.dueDate)
        viewModel.consumePendingTaskId()
      }
    }
  }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is UiEvent.ShowMessage -> {
          snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Short)
        }
        is UiEvent.TaskDeleted -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Task deleted",
              actionLabel = "Undo",
              duration = SnackbarDuration.Long,
            )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.restoreTask(event.task)
          }
        }
      }
    }
  }

  fun navigateTo(destination: AppDestination) {
    navController.navigate(destination.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail && !isEditorOpen) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.background,
          header = {
            if (currentDestination != AppDestination.Settings) {
              YtFab(
                onClick = {
                  val targetDate =
                    if (currentDestination == AppDestination.Calendar) uiState.selectedDate
                    else LocalDate.now()
                  openTaskEditor(null, targetDate)
                },
                modifier = Modifier.padding(vertical = 8.dp).testTag("rail_add_task_fab"),
              )
            }
          },
          modifier = Modifier.fillMaxHeight(),
        ) {
          AppDestination.bottomDestinations.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateTo(dest) },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = stringResource(dest.labelRes),
                )
              },
              label = { Text(stringResource(dest.labelRes)) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.onBackground,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  selectedTextColor = MaterialTheme.colorScheme.onBackground,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  indicatorColor = MaterialTheme.colorScheme.primary,
                ),
              modifier = Modifier.testTag("nav_${dest.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          if (!isEditorOpen) {
            Column {
              TopAppBar(
                title = {
                  if (currentDestination == AppDestination.Home) {
                    MyTasksLogo()
                  } else {
                    Text(
                      text = stringResource(currentDestination.titleRes),
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                },
                actions = {
                  if (currentDestination == AppDestination.Home) {
                    IconButton(
                      onClick = {
                        viewModel.clearFiltersAndSelectFilter(TaskFilter.ALL)
                        navigateTo(AppDestination.AllTasks)
                      },
                      modifier = Modifier.testTag("top_bar_search_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search tasks",
                        tint = MaterialTheme.colorScheme.onBackground,
                      )
                    }
                    val displayName = uiState.preferences.displayName.trim()
                    IconButton(
                      onClick = { navigateTo(AppDestination.Settings) },
                      modifier = Modifier.testTag("dashboard_profile_avatar"),
                    ) {
                      Box(
                        modifier =
                          Modifier.size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                      ) {
                        if (displayName.isNotEmpty()) {
                          Text(
                            text = displayName.first().uppercaseChar().toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                          )
                        } else {
                          Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = stringResource(R.string.settings_profile),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }
                  }
                },
                colors =
                  TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                  ),
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
          }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useNavRail && !isEditorOpen) {
            YouTubeBottomBar(
              destinations = AppDestination.bottomDestinations,
              currentRoute = currentRoute,
              onSelect = ::navigateTo,
            )
          }
        },
        floatingActionButton = {
          androidx.compose.animation.AnimatedVisibility(
            visible = !useNavRail && !isEditorOpen && currentDestination != AppDestination.Settings,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut(tween(150)) + fadeOut(tween(150)),
          ) {
            YtFab(
              onClick = {
                val targetDate =
                  if (currentDestination == AppDestination.Calendar) uiState.selectedDate
                  else LocalDate.now()
                openTaskEditor(null, targetDate)
              },
              modifier = Modifier.testTag("add_task_fab"),
            )
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            enterTransition = { fadeIn(tween(200)) },
            exitTransition = { fadeOut(tween(160)) },
            modifier =
              Modifier.fillMaxSize().widthIn(max = if (isEditorOpen) 720.dp else 760.dp),
          ) {
            composable(AppDestination.Home.route) {
              DashboardScreen(
                uiState = uiState,
                onToggleTask = viewModel::toggleTaskCompletion,
                onEditTask = { task -> openTaskEditor(task, task.dueDate) },
                onDeleteTask = viewModel::deleteTask,
                onAddTaskClick = { openTaskEditor(null, LocalDate.now()) },
                onNavigateToFilter = { filter ->
                  viewModel.clearFiltersAndSelectFilter(filter)
                  navigateTo(AppDestination.AllTasks)
                },
                onNavigateToCategory = { category ->
                  viewModel.clearFiltersAndSelectCategory(category)
                  navigateTo(AppDestination.AllTasks)
                },
                onNavigateToSettings = { navigateTo(AppDestination.Settings) },
              )
            }

            composable(AppDestination.Calendar.route) {
              CalendarScreen(
                uiState = uiState,
                onSelectDate = viewModel::selectDate,
                onPreviousMonth = viewModel::previousMonth,
                onNextMonth = viewModel::nextMonth,
                onJumpToToday = viewModel::jumpToToday,
                onToggleTask = viewModel::toggleTaskCompletion,
                onEditTask = { task -> openTaskEditor(task, task.dueDate) },
                onDeleteTask = viewModel::deleteTask,
                onAddTaskForDate = { date -> openTaskEditor(null, date) },
              )
            }

            composable(AppDestination.AllTasks.route) {
              AllTasksScreen(
                uiState = uiState,
                onFilterChange = viewModel::setFilter,
                onCategoryChange = viewModel::setCategoryFilter,
                onSortChange = viewModel::setSortOrder,
                onSearchChange = viewModel::setSearchQuery,
                onToggleTask = viewModel::toggleTaskCompletion,
                onEditTask = { task -> openTaskEditor(task, task.dueDate) },
                onDeleteTask = viewModel::deleteTask,
                onAddTaskClick = { openTaskEditor(null, LocalDate.now()) },
              )
            }

            composable(AppDestination.Settings.route) {
              SettingsScreen(
                uiState = uiState,
                onThemeChange = viewModel::setThemeMode,
                onDisplayNameChange = viewModel::setDisplayName,
                onRemindersToggle = viewModel::setRemindersEnabled,
                onClearCompleted = viewModel::clearCompletedTasks,
                onShowMessage = viewModel::notifyMessage,
              )
            }

            composable(
              route = ROUTE_TASK_EDITOR,
              enterTransition = {
                slideInVertically(tween(260)) { it / 4 } + fadeIn(tween(220))
              },
              exitTransition = {
                slideOutVertically(tween(200)) { it / 4 } + fadeOut(tween(180))
              },
            ) {
              AddEditTaskScreen(
                existingTask = editingTask,
                initialDate = editorInitialDate,
                onNavigateBack = { navController.popBackStack() },
                onSave = { title, desc, category, priority, date, time, repeat, reminder ->
                  viewModel.saveTask(
                    existingTask = editingTask,
                    title = title,
                    description = desc,
                    category = category,
                    priority = priority,
                    dueDate = date,
                    dueTime = time,
                    repeatRule = repeat,
                    reminderEnabled = reminder,
                  )
                  navController.popBackStack()
                },
                onDelete = { task ->
                  viewModel.deleteTask(task)
                  navController.popBackStack()
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MyTasksLogo() {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier =
        Modifier.size(width = 32.dp, height = 22.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(MaterialTheme.colorScheme.primary),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Check,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(15.dp),
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = stringResource(R.string.app_name),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onBackground,
    )
  }
}

@Composable
private fun YouTubeBottomBar(
  destinations: List<AppDestination>,
  currentRoute: String,
  onSelect: (AppDestination) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    tonalElevation = 0.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Row(
        modifier = Modifier.fillMaxWidth().height(60.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        destinations.forEach { dest ->
          val selected = currentRoute == dest.route
          val iconScale by
            animateFloatAsState(
              targetValue = if (selected) 1.1f else 1f,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
              label = "yt_nav_scale_${dest.route}",
            )
          val contentColor =
            if (selected) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.onSurfaceVariant

          Box(
            modifier =
              Modifier.weight(1f)
                .fillMaxHeight()
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = { onSelect(dest) },
                )
                .testTag("nav_${dest.route}"),
            contentAlignment = Alignment.Center,
          ) {
            // Crisp YouTube red active top indicator bar
            if (selected) {
              Box(
                modifier =
                  Modifier.align(Alignment.TopCenter)
                    .width(28.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                    .background(MaterialTheme.colorScheme.primary)
              )
            }

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                contentDescription = stringResource(dest.labelRes),
                tint = contentColor,
                modifier = Modifier.size(23.dp).scale(iconScale),
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(dest.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun YtFab(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (pressed) 0.92f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "yt_fab_scale",
    )

  FloatingActionButton(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(16.dp),
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = Color.White,
    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
    modifier = modifier.scale(scale),
  ) {
    Icon(
      imageVector = Icons.Rounded.Add,
      contentDescription = stringResource(R.string.fab_add_task),
      modifier = Modifier.size(26.dp),
    )
  }
}
