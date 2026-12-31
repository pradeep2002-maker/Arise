package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.MyTasksApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != NotificationHelper.ACTION_MARK_DONE) return
    val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
    if (taskId <= 0L) return

    val pendingResult = goAsync()
    val app = context.applicationContext as? MyTasksApplication
    CoroutineScope(Dispatchers.IO).launch {
      try {
        if (app != null) {
          val task = app.container.taskRepository.getTaskById(taskId)
          if (task != null && !task.isCompleted) {
            app.container.taskRepository.toggleTaskCompletion(task)
          }
        }
        NotificationHelper.cancelNotification(context, taskId)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
