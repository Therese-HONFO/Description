package com.example.myapplicationinterface.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.myapplicationinterface.data.Task
import com.example.myapplicationinterface.data.TaskRepository

class TaskViewModel : ViewModel() {

    private val repository = TaskRepository()

    val tasks: LiveData<List<Task>> = repository.tasks

    fun getTask(id: String): Task? {
        return repository.getTaskById(id)
    }

    fun addTask(title: String, description: String, endDate: String, isDone: Boolean = false) {
        if (title.isNotBlank()) {
            repository.addTask(title, description, endDate, isDone)
        }
    }

    /**
     * Méthode appelée par l'UI/Adapter pour mettre à jour le statut d'une tâche.
     * Transmet l'action au Repository.
     */
    fun toggleTaskStatus(taskId: String, isDone: Boolean) {
        repository.toggleTaskStatus(taskId, isDone)
    }

    fun deleteTask(taskId: String) {
        repository.deleteTask(taskId)
    }
}