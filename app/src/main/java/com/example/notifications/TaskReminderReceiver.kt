package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.MyTasksApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
    if (taskId <= 0L) return

    val pendingResult = goAsync()
    val app = context.applicationContext as? MyTasksApplication
    CoroutineScope(Dispatchers.IO).launch {
      try {
        if (app != null) {
          val prefs = app.container.preferencesRepository.getCurrentPreferences()
          if (!prefs.remindersEnabled) return@launch
          val task = app.container.taskRepository.getTaskById(taskId)
          if (task != null && !task.isCompleted && task.reminderEnabled) {
            NotificationHelper.showTaskReminder(context, task)
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
