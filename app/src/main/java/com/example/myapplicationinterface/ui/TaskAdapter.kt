package com.example.myapplicationinterface.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationinterface.data.Task
import com.example.myapplicationinterface.databinding.ItemTaskBinding

class TaskAdapter(
    private val onItemClick: (Task) -> Unit,
    private val onStatusChange: (Task, Boolean) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.textViewTitle.text = task.title
            binding.textViewDate.text = task.endDate

            // Eviter le déclenchement intempestif du listener lors du bind
            binding.checkBoxStatus.setOnCheckedChangeListener(null)
            binding.checkBoxStatus.isChecked = task.isDone

            // Effet visuel barré si la tâche est terminée
            if (task.isDone) {
                binding.textViewTitle.paintFlags =
                    binding.textViewTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.textViewTitle.paintFlags =
                    binding.textViewTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // FLUX DE MISE À JOUR DU STATUT :
            // Listener de la CheckBox -> appelle la lambda passée en paramètre
            binding.checkBoxStatus.setOnCheckedChangeListener { _, isChecked ->
                onStatusChange(task, isChecked)
            }

            // CLIC SUR L'ITEM : Navigation vers le détail
            binding.root.setOnClickListener {
                onItemClick(task)
            }

            // SUPPRESSION DE LA TÂCHE
            binding.buttonDelete.setOnClickListener {
                onDeleteClick(task)
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}