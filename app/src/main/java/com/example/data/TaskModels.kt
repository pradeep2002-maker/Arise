package com.example.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TaskCategory(val label: String) {
  PERSONAL("Personal"),
  EDUCATION("Education"),
  WORK("Work"),
  SHOPPING("Shopping"),
  OTHER("Other"),
}

enum class TaskPriority(val label: String, val sortRank: Int) {
  HIGH("High", 0),
  MEDIUM("Medium", 1),
  LOW("Low", 2),
}

enum class RepeatRule(val label: String) {
  NONE("No repeat"),
  DAILY("Daily"),
  WEEKLY("Weekly"),
  MONTHLY("Monthly"),
}

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class TaskFilter(val label: String) {
  ALL("All"),
  TODAY("Today"),
  UPCOMING("Upcoming"),
  PENDING("Pending"),
  COMPLETED("Completed"),
}

enum class TaskSort(val label: String) {
  DUE_DATE("Due date"),
  PRIORITY("Priority"),
  CREATED("Newest"),
}

data class Task(
  val id: Long = 0L,
  val title: String,
  val description: String = "",
  val category: TaskCategory = TaskCategory.PERSONAL,
  val priority: TaskPriority = TaskPriority.MEDIUM,
  val repeatRule: RepeatRule = RepeatRule.NONE,
  val dueDate: LocalDate = LocalDate.now(),
  val dueTime: LocalTime? = null,
  val reminderEnabled: Boolean = false,
  val isCompleted: Boolean = false,
  val completedAt: Long? = null,
  val nextOccurrenceCreated: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
) {
  fun nextDueDate(): LocalDate? =
    when (repeatRule) {
      RepeatRule.NONE -> null
      RepeatRule.DAILY -> dueDate.plusDays(1)
      RepeatRule.WEEKLY -> dueDate.plusWeeks(1)
      RepeatRule.MONTHLY -> dueDate.plusMonths(1)
    }

  fun reminderTriggerAtMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long {
    val time = dueTime ?: LocalTime.of(9, 0)
    return LocalDateTime.of(dueDate, time).atZone(zoneId).toInstant().toEpochMilli()
  }

  fun isDueToday(today: LocalDate = LocalDate.now()): Boolean = dueDate == today

  fun isOverdue(today: LocalDate = LocalDate.now()): Boolean = !isCompleted && dueDate.isBefore(today)

  fun formattedDate(today: LocalDate = LocalDate.now()): String =
    when (dueDate) {
      today -> "Today"
      today.plusDays(1) -> "Tomorrow"
      today.minusDays(1) -> "Yesterday"
      else -> {
        val pattern = if (dueDate.year == today.year) "EEE, MMM d" else "MMM d, yyyy"
        dueDate.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
      }
    }

  fun formattedTime(): String? =
    dueTime?.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
}

fun epochMillisToLocalDate(millis: Long): LocalDate =
  Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()

fun localDateToUtcEpochMillis(date: LocalDate): Long =
  date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
