package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.TaskCategory
import com.example.data.TaskPriority
import com.example.ui.theme.LocalTaskAccents

fun TaskCategory.icon(): ImageVector =
  when (this) {
    TaskCategory.PERSONAL -> Icons.Rounded.Person
    TaskCategory.EDUCATION -> Icons.Rounded.School
    TaskCategory.WORK -> Icons.Rounded.Work
    TaskCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    TaskCategory.OTHER -> Icons.Rounded.MoreHoriz
  }

@Composable
fun TaskCategory.accentColor(): Color {
  val accents = LocalTaskAccents.current
  return when (this) {
    TaskCategory.PERSONAL -> accents.personal
    TaskCategory.EDUCATION -> accents.education
    TaskCategory.WORK -> accents.work
    TaskCategory.SHOPPING -> accents.shopping
    TaskCategory.OTHER -> accents.other
  }
}

@Composable
fun TaskPriority.accentColor(): Color {
  val accents = LocalTaskAccents.current
  return when (this) {
    TaskPriority.HIGH -> accents.highPriority
    TaskPriority.MEDIUM -> accents.mediumPriority
    TaskPriority.LOW -> accents.lowPriority
  }
}

fun TaskPriority.icon(): ImageVector = Icons.Rounded.Flag
