package com.example

import android.app.Application
import com.example.notifications.NotificationHelper

class MyTasksApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    NotificationHelper.createNotificationChannel(this)
  }
}
