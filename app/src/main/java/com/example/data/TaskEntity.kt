package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "tasks")
data class TaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val description: String = "",
  val category: String = TaskCategory.PERSONAL.name,
  val priority: String = TaskPriority.MEDIUM.name,
  val repeatRule: String = RepeatRule.NONE.name,
  val dueDateEpochDay: Long,
  val dueTimeMinutes: Int? = null,
  val reminderEnabled: Boolean = false,
  val isCompleted: Boolean = false,
  val completedAt: Long? = null,
  val nextOccurrenceCreated: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

fun TaskEntity.toDomain(): Task =
  Task(
    id = id,
    title = title,
    description = description,
    category = runCatching { TaskCategory.valueOf(category) }.getOrDefault(TaskCategory.OTHER),
    priority = runCatching { TaskPriority.valueOf(priority) }.getOrDefault(TaskPriority.MEDIUM),
    repeatRule = runCatching { RepeatRule.valueOf(repeatRule) }.getOrDefault(RepeatRule.NONE),
    dueDate = LocalDate.ofEpochDay(dueDateEpochDay),
    dueTime = dueTimeMinutes?.let { LocalTime.of((it / 60).coerceIn(0, 23), (it % 60).coerceIn(0, 59)) },
    reminderEnabled = reminderEnabled,
    isCompleted = isCompleted,
    completedAt = completedAt,
    nextOccurrenceCreated = nextOccurrenceCreated,
    createdAt = createdAt,
  )

fun Task.toEntity(): TaskEntity =
  TaskEntity(
    id = id,
    title = title.trim(),
    description = description.trim(),
    category = category.name,
    priority = priority.name,
    repeatRule = repeatRule.name,
    dueDateEpochDay = dueDate.toEpochDay(),
    dueTimeMinutes = dueTime?.let { it.hour * 60 + it.minute },
    reminderEnabled = reminderEnabled,
    isCompleted = isCompleted,
    completedAt = completedAt,
    nextOccurrenceCreated = nextOccurrenceCreated,
    createdAt = createdAt,
  )
