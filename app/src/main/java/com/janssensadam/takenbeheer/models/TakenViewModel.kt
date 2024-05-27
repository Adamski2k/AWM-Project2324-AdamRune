package com.janssensadam.takenbeheer.models

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.janssensadam.takenbeheer.network.Task

class TakenViewModel : ViewModel() {
    var tasks by mutableStateOf(listOf<Task>())
        private set

    fun updateTasks(tasks: List<Task>) {
        this.tasks = tasks
    }

    fun addTask(task: Task) {
        tasks = tasks + task
    }

    fun updateTaskStatus(taskId: Int, statusId: Int) {
        tasks = tasks.map { task ->
            if (task.task_id == taskId) task.copy(status_id = statusId) else task
        }
    }
}
