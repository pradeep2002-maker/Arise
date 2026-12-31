package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
  @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDateEpochDay ASC, dueTimeMinutes ASC, createdAt DESC")
  fun observeAllTasks(): Flow<List<TaskEntity>>

  @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
  suspend fun getTaskById(id: Long): TaskEntity?

  @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND reminderEnabled = 1")
  suspend fun getPendingReminderTasks(): List<TaskEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTask(task: TaskEntity): Long

  @Update
  suspend fun updateTask(task: TaskEntity)

  @Delete
  suspend fun deleteTask(task: TaskEntity)

  @Query("DELETE FROM tasks WHERE id = :id")
  suspend fun deleteTaskById(id: Long)

  @Query("DELETE FROM tasks WHERE isCompleted = 1")
  suspend fun deleteCompletedTasks()
}
