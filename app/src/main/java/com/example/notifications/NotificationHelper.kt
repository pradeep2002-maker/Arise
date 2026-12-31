package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.Task

object NotificationHelper {
  const val CHANNEL_ID = "my_tasks_reminders"
  const val EXTRA_TASK_ID = "extra_task_id"
  const val ACTION_MARK_DONE = "com.example.ACTION_MARK_TASK_DONE"
  private const val TEST_NOTIFICATION_ID = 900_001

  fun createNotificationChannel(context: Context) {
    val name = context.getString(R.string.notification_channel_name)
    val description = context.getString(R.string.notification_channel_description)
    val channel =
      NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_HIGH).apply {
        this.description = description
        enableVibration(true)
      }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager?.createNotificationChannel(channel)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  fun showTaskReminder(context: Context, task: Task) {
    if (!hasNotificationPermission(context)) return
    createNotificationChannel(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_TASK_ID, task.id)
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        task.id.toInt(),
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val doneIntent =
      Intent(context, TaskActionReceiver::class.java).apply {
        action = ACTION_MARK_DONE
        putExtra(EXTRA_TASK_ID, task.id)
      }
    val donePendingIntent =
      PendingIntent.getBroadcast(
        context,
        task.id.toInt() + 100_000,
        doneIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val bodyText =
      if (task.description.isNotBlank()) {
        task.description
      } else {
        val timeLabel = task.formattedTime()
        if (timeLabel != null) "${task.category.label} • ${task.priority.label} priority • $timeLabel"
        else "${task.category.label} • ${task.priority.label} priority"
      }

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_check)
        .setContentTitle(task.title)
        .setContentText(bodyText)
        .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(openPendingIntent)
        .addAction(
          R.drawable.ic_notification_check,
          context.getString(R.string.notification_action_done),
          donePendingIntent,
        )
        .build()

    runCatching { NotificationManagerCompat.from(context).notify(task.id.toInt(), notification) }
  }

  fun cancelNotification(context: Context, taskId: Long) {
    NotificationManagerCompat.from(context).cancel(taskId.toInt())
  }

  fun showTestNotification(context: Context): Boolean {
    if (!hasNotificationPermission(context)) return false
    createNotificationChannel(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        context,
        TEST_NOTIFICATION_ID,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_check)
        .setContentTitle(context.getString(R.string.notification_test_title))
        .setContentText(context.getString(R.string.notification_test_body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(openPendingIntent)
        .build()

    return runCatching {
        NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, notification)
      }
      .isSuccess
  }
}
