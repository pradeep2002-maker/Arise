package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeMode
import com.example.notifications.NotificationHelper
import com.example.ui.MyTasksApp
import com.example.ui.TaskViewModel
import com.example.ui.theme.MyTasksTheme

class MainActivity : ComponentActivity() {
  private val taskViewModel: TaskViewModel by viewModels {
    val container = (application as MyTasksApplication).container
    TaskViewModel.factory(
      taskRepository = container.taskRepository,
      preferencesRepository = container.preferencesRepository,
    )
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    handleTaskIntent(intent)

    setContent {
      val uiState by taskViewModel.uiState.collectAsStateWithLifecycle()
      val isDark =
        when (uiState.preferences.themeMode) {
          ThemeMode.SYSTEM -> isSystemInDarkTheme()
          ThemeMode.LIGHT -> false
          ThemeMode.DARK -> true
        }

      SideEffect {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
      }

      MyTasksTheme(darkTheme = isDark) {
        MyTasksApp(viewModel = taskViewModel)
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleTaskIntent(intent)
  }

  private fun handleTaskIntent(intent: Intent?) {
    val taskId = intent?.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L) ?: -1L
    if (taskId > 0L) {
      taskViewModel.openTaskById(taskId)
      intent?.removeExtra(NotificationHelper.EXTRA_TASK_ID)
    }
  }
}
