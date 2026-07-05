package com.utb.taskify

import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    val allTasks: LiveData<List<Task>>

    init {
        val dao = TaskDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(dao)
        allTasks = repository.allTasks.asLiveData()
    }

    fun insert(task: Task) = viewModelScope.launch { repository.insert(task) }

    // FITUR UPDATE: Ditambahkan agar status selesai bisa diperbarui di database SQLite
    fun update(task: Task) = viewModelScope.launch { repository.update(task) }

    fun delete(task: Task) = viewModelScope.launch { repository.delete(task) }

    fun searchTasks(query: String): LiveData<List<Task>> {
        return repository.searchTasks("%$query%").asLiveData()
    }

    fun filterTasks(priority: String): LiveData<List<Task>> {
        return repository.getTasksByPriority(priority).asLiveData()
    }
}