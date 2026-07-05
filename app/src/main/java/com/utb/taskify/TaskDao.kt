package com.utb.taskify

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM task_table ORDER BY id DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTask(task: Task)

    // JAWABAN SOLUSI: Fungsi update yang hilang kita tambahkan kembali di sini
    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // Fitur Pencarian berdasarkan Judul
    @Query("SELECT * FROM task_table WHERE title LIKE :searchQuery ORDER BY id DESC")
    fun searchTasks(searchQuery: String): Flow<List<Task>>

    // Fitur Filter berdasarkan Tingkat Prioritas
    @Query("SELECT * FROM task_table WHERE priority = :priority ORDER BY id DESC")
    fun getTasksByPriority(priority: String): Flow<List<Task>>
}