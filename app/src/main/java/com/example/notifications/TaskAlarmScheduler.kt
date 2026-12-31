package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.Task

class TaskAlarmScheduler(private val context: Context) {
  private val alarmManager = context.getSystemService(AlarmManager::class.java)

  fun schedule(task: Task) {
    if (task.id <= 0L || task.isCompleted || !task.reminderEnabled) {
      cancel(task.id)
      return
    }
    val triggerAtMillis = task.reminderTriggerAtMillis()
    if (triggerAtMillis <= System.currentTimeMillis()) {
      cancel(task.id)
      return
    }
    val pendingIntent = buildPendingIntent(task.id)
    val manager = alarmManager ?: return
    val canScheduleExact =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        manager.canScheduleExactAlarms()
      } else {
        true
      }
    runCatching {
      if (canScheduleExact) {
        manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
      } else {
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
      }
    }.onFailure {
      runCatching {
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
      }
    }
  }

  fun cancel(taskId: Long) {
    if (taskId <= 0L) return
    val manager = alarmManager ?: return
    val pendingIntent = buildPendingIntent(taskId)
    manager.cancel(pendingIntent)
    pendingIntent.cancel()
  }

  private fun buildPendingIntent(taskId: Long): PendingIntent {
    val intent =
      Intent(context, TaskReminderReceiver::class.java).apply {
        putExtra(NotificationHelper.EXTRA_TASK_ID, taskId)
      }
    return PendingIntent.getBroadcast(
      context,
      taskId.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
