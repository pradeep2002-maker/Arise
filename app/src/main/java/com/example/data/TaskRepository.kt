package com.example.data

import com.example.notifications.NotificationHelper
import com.example.notifications.TaskAlarmScheduler
import android.content.Context
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(
  private val context: Context,
  private val taskDao: TaskDao,
  private val preferencesRepository: PreferencesRepository,
  private val alarmScheduler: TaskAlarmScheduler,
) {
  val allTasks: Flow<List<Task>> =
    taskDao.observeAllTasks().map { entities -> entities.map { it.toDomain() } }

  suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)?.toDomain()

  suspend fun addTask(task: Task): Long {
    val insertedId = taskDao.insertTask(task.toEntity().copy(id = 0L))
    val saved = task.copy(id = insertedId)
    syncAlarmIfEnabled(saved)
    return insertedId
  }

  suspend fun updateTask(task: Task) {
    taskDao.updateTask(task.toEntity())
    syncAlarmIfEnabled(task)
  }

  suspend fun restoreTask(task: Task) {
    val insertedId = taskDao.insertTask(task.toEntity())
    syncAlarmIfEnabled(task.copy(id = insertedId))
  }

  suspend fun deleteTask(task: Task) {
    alarmScheduler.cancel(task.id)
    NotificationHelper.cancelNotification(context, task.id)
    taskDao.deleteTaskById(task.id)
  }

  suspend fun clearCompletedTasks() {
    taskDao.deleteCompletedTasks()
  }

  /**
   * Toggles completion state of [task].
   * If marking a repeating task complete for the first time, inserts its next occurrence
   * and returns that next due date.
   */
  suspend fun toggleTaskCompletion(task: Task): LocalDate? {
    val newCompleted = !task.isCompleted
    var nextScheduledDate: LocalDate? = null
    val shouldSpawnNext =
      newCompleted && task.repeatRule != RepeatRule.NONE && !task.nextOccurrenceCreated

    val updatedTask =
      task.copy(
        isCompleted = newCompleted,
        completedAt = if (newCompleted) System.currentTimeMillis() else null,
        nextOccurrenceCreated = task.nextOccurrenceCreated || shouldSpawnNext,
      )
    taskDao.updateTask(updatedTask.toEntity())

    if (newCompleted) {
      alarmScheduler.cancel(task.id)
      NotificationHelper.cancelNotification(context, task.id)
    } else {
      syncAlarmIfEnabled(updatedTask)
    }

    if (shouldSpawnNext) {
      var candidateDate = task.nextDueDate()
      val today = LocalDate.now()
      while (candidateDate != null && candidateDate.isBefore(today)) {
        candidateDate =
          when (task.repeatRule) {
            RepeatRule.DAILY -> candidateDate.plusDays(1)
            RepeatRule.WEEKLY -> candidateDate.plusWeeks(1)
            RepeatRule.MONTHLY -> candidateDate.plusMonths(1)
            RepeatRule.NONE -> null
          }
      }
      if (candidateDate != null) {
        val nextTask =
          task.copy(
            id = 0L,
            dueDate = candidateDate,
            isCompleted = false,
            completedAt = null,
            nextOccurrenceCreated = false,
            createdAt = System.currentTimeMillis(),
          )
        val newId = taskDao.insertTask(nextTask.toEntity())
        syncAlarmIfEnabled(nextTask.copy(id = newId))
        nextScheduledDate = candidateDate
      }
    }

    return nextScheduledDate
  }

  suspend fun rescheduleAllReminders() {
    val prefs = preferencesRepository.getCurrentPreferences()
    val pending = taskDao.getPendingReminderTasks().map { it.toDomain() }
    pending.forEach { task ->
      if (prefs.remindersEnabled) {
        alarmScheduler.schedule(task)
      } else {
        alarmScheduler.cancel(task.id)
      }
    }
  }

  suspend fun cancelAllReminders() {
    val pending = taskDao.getPendingReminderTasks()
    pending.forEach { alarmScheduler.cancel(it.id) }
  }

  private suspend fun syncAlarmIfEnabled(task: Task) {
    val prefs = preferencesRepository.getCurrentPreferences()
    if (prefs.remindersEnabled && task.reminderEnabled && !task.isCompleted) {
      alarmScheduler.schedule(task)
    } else {
      alarmScheduler.cancel(task.id)
    }
  }
}
