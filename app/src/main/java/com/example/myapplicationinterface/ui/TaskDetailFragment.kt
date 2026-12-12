package com.example.myapplicationinterface.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplicationinterface.data.Task
import com.example.myapplicationinterface.databinding.FragmentTaskDetailBinding

class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private var currentTaskId: String? = null
    private var currentTask: Task? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentTaskId = arguments?.getString("taskId")

        observeTask()

        binding.buttonDeleteDetail.setOnClickListener {
            currentTaskId?.let { id ->
                viewModel.deleteTask(id)
                Toast.makeText(requireContext(), "Tâche supprimée", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        // Clic sur le Chip de statut pour changer dynamiquement le statut
        binding.chipStatus.setOnClickListener {
            currentTask?.let { task ->
                val newStatus = !task.isDone
                viewModel.toggleTaskStatus(task.id, newStatus)
            }
        }
    }

    private fun observeTask() {
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            currentTask = tasks.find { it.id == currentTaskId }
            currentTask?.let { task ->
                displayTask(task)
            }
        }
    }

    private fun displayTask(task: Task) {
        binding.textViewDetailTitle.text = task.title
        binding.textViewDetailDate.text = task.endDate
        binding.textViewDetailDescription.text =
            if (task.description.isNotBlank()) task.description else "Aucune description renseignée."

        if (task.isDone) {
            binding.chipStatus.text = "done"
            binding.chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light)
        } else {
            binding.chipStatus.text = "non fait"
            binding.chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}