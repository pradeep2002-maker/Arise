package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.RepeatRule
import com.example.data.Task
import com.example.data.TaskCategory
import com.example.data.TaskFilter
import com.example.data.TaskPriority
import com.example.data.TaskRepository
import com.example.data.TaskSort
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TasksUiState(
  val allTasks: List<Task> = emptyList(),
  val filter: TaskFilter = TaskFilter.ALL,
  val selectedCategory: TaskCategory? = null,
  val sortOrder: TaskSort = TaskSort.DUE_DATE,
  val searchQuery: String = "",
  val calendarMonth: YearMonth = YearMonth.now(),
  val selectedDate: LocalDate = LocalDate.now(),
  val preferences: UserPreferences = UserPreferences(),
  val isLoaded: Boolean = false,
) {
  val today: LocalDate
    get() = LocalDate.now()

  val totalCount: Int
    get() = allTasks.size

  val completedCount: Int
    get() = allTasks.count { it.isCompleted }

  val pendingCount: Int
    get() = allTasks.count { !it.isCompleted }

  val todayTasks: List<Task>
    get() =
      allTasks
        .filter { it.dueDate == today }
        .sortedWith(
          compareBy<Task>({ it.isCompleted }, { it.priority.sortRank }, { it.dueTime ?: LocalTime.MAX })
        )

  val todayCompletedCount: Int
    get() = todayTasks.count { it.isCompleted }

  val todayProgress: Float
    get() =
      if (todayTasks.isEmpty()) {
        if (allTasks.isEmpty()) 0f else completedCount.toFloat() / totalCount.toFloat()
      } else {
        todayCompletedCount.toFloat() / todayTasks.size.toFloat()
      }

  val upcomingTasks: List<Task>
    get() =
      allTasks
        .filter { !it.isCompleted && it.dueDate.isAfter(today) }
        .sortedWith(compareBy<Task>({ it.dueDate }, { it.dueTime ?: LocalTime.MAX }, { it.priority.sortRank }))

  val filteredTasks: List<Task>
    get() {
      val base =
        allTasks.filter { task ->
          val matchesFilter =
            when (filter) {
              TaskFilter.ALL -> true
              TaskFilter.TODAY -> task.dueDate == today
              TaskFilter.UPCOMING -> !task.isCompleted && task.dueDate.isAfter(today)
              TaskFilter.PENDING -> !task.isCompleted
              TaskFilter.COMPLETED -> task.isCompleted
            }
          val matchesCategory = selectedCategory == null || task.category == selectedCategory
          val matchesSearch =
            searchQuery.isBlank() ||
              task.title.contains(searchQuery, ignoreCase = true) ||
              task.description.contains(searchQuery, ignoreCase = true) ||
              task.category.label.contains(searchQuery, ignoreCase = true)
          matchesFilter && matchesCategory && matchesSearch
        }

      return when (sortOrder) {
        TaskSort.DUE_DATE ->
          base.sortedWith(
            compareBy<Task>({ it.isCompleted }, { it.dueDate }, { it.dueTime ?: LocalTime.MAX }, { it.priority.sortRank })
          )
        TaskSort.PRIORITY ->
          base.sortedWith(
            compareBy<Task>({ it.isCompleted }, { it.priority.sortRank }, { it.dueDate }, { it.dueTime ?: LocalTime.MAX })
          )
        TaskSort.CREATED ->
          base.sortedWith(compareBy<Task>({ it.isCompleted }, { -it.createdAt }))
      }
    }

  val tasksByDate: Map<LocalDate, List<Task>>
    get() = allTasks.groupBy { it.dueDate }

  val tasksForSelectedDate: List<Task>
    get() =
      tasksByDate[selectedDate]
        .orEmpty()
        .sortedWith(
          compareBy<Task>({ it.isCompleted }, { it.dueTime ?: LocalTime.MAX }, { it.priority.sortRank })
        )

  val categoryCounts: Map<TaskCategory, Int>
    get() =
      TaskCategory.entries.associateWith { category ->
        allTasks.count { it.category == category && !it.isCompleted }
      }
}

sealed interface UiEvent {
  data class ShowMessage(val message: String) : UiEvent
  data class TaskDeleted(val task: Task) : UiEvent
}

private data class LocalControlsState(
  val filter: TaskFilter = TaskFilter.ALL,
  val selectedCategory: TaskCategory? = null,
  val sortOrder: TaskSort = TaskSort.DUE_DATE,
  val searchQuery: String = "",
  val calendarMonth: YearMonth = YearMonth.now(),
  val selectedDate: LocalDate = LocalDate.now(),
)

class TaskViewModel(
  private val taskRepository: TaskRepository,
  private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val controls = MutableStateFlow(LocalControlsState())
  private val _events = MutableSharedFlow<UiEvent>()
  val events = _events.asSharedFlow()

  private val _editingTaskId = MutableStateFlow<Long?>(null)
  val editingTaskId: StateFlow<Long?> = _editingTaskId.asStateFlow()

  val uiState: StateFlow<TasksUiState> =
    combine(taskRepository.allTasks, preferencesRepository.preferences, controls) {
        tasks,
        prefs,
        ctrl ->
        TasksUiState(
          allTasks = tasks,
          filter = ctrl.filter,
          selectedCategory = ctrl.selectedCategory,
          sortOrder = ctrl.sortOrder,
          searchQuery = ctrl.searchQuery,
          calendarMonth = ctrl.calendarMonth,
          selectedDate = ctrl.selectedDate,
          preferences = prefs,
          isLoaded = true,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
      )

  fun setFilter(filter: TaskFilter) {
    controls.update { it.copy(filter = filter) }
  }

  fun setCategoryFilter(category: TaskCategory?) {
    controls.update { it.copy(selectedCategory = if (it.selectedCategory == category) null else category) }
  }

  fun setSortOrder(sort: TaskSort) {
    controls.update { it.copy(sortOrder = sort) }
  }

  fun setSearchQuery(query: String) {
    controls.update { it.copy(searchQuery = query) }
  }

  fun selectDate(date: LocalDate) {
    controls.update { it.copy(selectedDate = date, calendarMonth = YearMonth.from(date)) }
  }

  fun previousMonth() {
    controls.update { it.copy(calendarMonth = it.calendarMonth.minusMonths(1)) }
  }

  fun nextMonth() {
    controls.update { it.copy(calendarMonth = it.calendarMonth.plusMonths(1)) }
  }

  fun jumpToToday() {
    val today = LocalDate.now()
    controls.update { it.copy(selectedDate = today, calendarMonth = YearMonth.from(today)) }
  }

  fun clearFiltersAndSelectCategory(category: TaskCategory) {
    controls.update {
      it.copy(filter = TaskFilter.ALL, selectedCategory = category, searchQuery = "")
    }
  }

  fun clearFiltersAndSelectFilter(filter: TaskFilter) {
    controls.update { it.copy(filter = filter, selectedCategory = null, searchQuery = "") }
  }

  fun saveTask(
    existingTask: Task?,
    title: String,
    description: String,
    category: TaskCategory,
    priority: TaskPriority,
    dueDate: LocalDate,
    dueTime: LocalTime?,
    repeatRule: RepeatRule,
    reminderEnabled: Boolean,
  ) {
    viewModelScope.launch {
      val cleanTitle = title.trim()
      if (cleanTitle.isEmpty()) return@launch
      val normalizedTime = if (reminderEnabled && dueTime == null) LocalTime.of(9, 0) else dueTime

      if (existingTask == null) {
        taskRepository.addTask(
          Task(
            title = cleanTitle,
            description = description.trim(),
            category = category,
            priority = priority,
            repeatRule = repeatRule,
            dueDate = dueDate,
            dueTime = normalizedTime,
            reminderEnabled = reminderEnabled,
          )
        )
        _events.emit(UiEvent.ShowMessage("Task added"))
      } else {
        taskRepository.updateTask(
          existingTask.copy(
            title = cleanTitle,
            description = description.trim(),
            category = category,
            priority = priority,
            repeatRule = repeatRule,
            dueDate = dueDate,
            dueTime = normalizedTime,
            reminderEnabled = reminderEnabled,
          )
        )
        _events.emit(UiEvent.ShowMessage("Task updated"))
      }
    }
  }

  fun toggleTaskCompletion(task: Task) {
    viewModelScope.launch {
      val nextDate = taskRepository.toggleTaskCompletion(task)
      if (nextDate != null) {
        val label =
          nextDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
        _events.emit(UiEvent.ShowMessage("Completed! Next task scheduled for $label"))
      }
    }
  }

  fun deleteTask(task: Task) {
    viewModelScope.launch {
      taskRepository.deleteTask(task)
      _events.emit(UiEvent.TaskDeleted(task))
    }
  }

  fun restoreTask(task: Task) {
    viewModelScope.launch { taskRepository.restoreTask(task) }
  }

  fun clearCompletedTasks() {
    viewModelScope.launch {
      taskRepository.clearCompletedTasks()
      _events.emit(UiEvent.ShowMessage("Completed tasks cleared"))
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setDisplayName(name: String) {
    viewModelScope.launch {
      preferencesRepository.setDisplayName(name)
      _events.emit(UiEvent.ShowMessage("Display name saved"))
    }
  }

  fun setRemindersEnabled(enabled: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setRemindersEnabled(enabled)
      if (enabled) {
        taskRepository.rescheduleAllReminders()
      } else {
        taskRepository.cancelAllReminders()
      }
    }
  }

  fun notifyMessage(message: String) {
    viewModelScope.launch { _events.emit(UiEvent.ShowMessage(message)) }
  }

  fun openTaskById(taskId: Long) {
    _editingTaskId.value = taskId
  }

  fun consumePendingTaskId() {
    _editingTaskId.value = null
  }

  companion object {
    fun factory(
      taskRepository: TaskRepository,
      preferencesRepository: PreferencesRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return TaskViewModel(taskRepository, preferencesRepository) as T
        }
      }
  }
}
