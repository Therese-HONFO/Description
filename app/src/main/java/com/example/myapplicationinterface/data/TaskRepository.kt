package com.example.myapplicationinterface.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class TaskRepository {

    private val tasksList = mutableListOf(
        Task(
            id = "1",
            title = "titre 1",
            description = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.",
            endDate = "02 nov à 09h00",
            isDone = false
        ),
        Task(
            id = "2",
            title = "titre 2",
            description = "Réunion d'équipe et revue des objectifs du sprint.",
            endDate = "01 dec à 20h00",
            isDone = false
        ),
        Task(
            id = "3",
            title = "titre n",
            description = "Finaliser le projet TodoApp et préparer la démo.",
            endDate = "04 dec à 24h00",
            isDone = true
        )
    )

    private val _tasks = MutableLiveData<List<Task>>(tasksList.toList())
    val tasks: LiveData<List<Task>> = _tasks

    fun getTaskById(id: String): Task? {
        return tasksList.find { it.id == id }
    }

    fun addTask(title: String, description: String, endDate: String, isDone: Boolean) {
        val newTask = Task(
            title = title,
            description = description,
            endDate = endDate,
            isDone = isDone
        )
        tasksList.add(0, newTask)
        _tasks.value = tasksList.toList()
    }

    /**
     * Flux de mise à jour du statut d'une tâche.
     * Inverse la valeur de isDone pour la tâche ciblée par son id.
     */
    fun toggleTaskStatus(taskId: String, isDone: Boolean) {
        val index = tasksList.indexOfFirst { it.id == taskId }
        if (index != -1) {
            val updatedTask = tasksList[index].copy(isDone = isDone)
            tasksList[index] = updatedTask
            _tasks.value = tasksList.toList()
        }
    }

    fun deleteTask(taskId: String) {
        val removed = tasksList.removeAll { it.id == taskId }
        if (removed) {
            _tasks.value = tasksList.toList()
        }
    }
}