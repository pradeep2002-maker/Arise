package com.example

import android.content.Context
import com.example.data.MyTasksDatabase
import com.example.data.PreferencesRepository
import com.example.data.TaskRepository
import com.example.notifications.TaskAlarmScheduler

class AppContainer(context: Context) {
  private val appContext = context.applicationContext
  val database: MyTasksDatabase by lazy { MyTasksDatabase.getInstance(appContext) }
  val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(appContext) }
  val alarmScheduler: TaskAlarmScheduler by lazy { TaskAlarmScheduler(appContext) }
  val taskRepository: TaskRepository by lazy {
    TaskRepository(
      context = appContext,
      taskDao = database.taskDao(),
      preferencesRepository = preferencesRepository,
      alarmScheduler = alarmScheduler,
    )
  }
}
