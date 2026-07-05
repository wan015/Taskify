package com.utb.taskify

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_table")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val course: String,
    val deadline: String,
    val priority: String, // "Tinggi", "Sedang", atau "Rendah"
    val isCompleted: Boolean = false
)