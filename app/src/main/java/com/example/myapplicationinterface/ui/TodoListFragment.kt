package com.example.myapplicationinterface.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplicationinterface.R
import com.example.myapplicationinterface.data.Task
import com.example.myapplicationinterface.databinding.FragmentTodoListBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TodoListFragment : Fragment() {

    private var _binding: FragmentTodoListBinding? = null
    private val binding get() = _binding!!

    // Utilisation d'un ViewModel partagé à l'activité
    private val viewModel: TaskViewModel by activityViewModels()
    private lateinit var adapter: TaskAdapter

    private var allTasks: List<Task> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodoListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onItemClick = { task ->
                val bundle = bundleOf("taskId" to task.id)
                findNavController().navigate(
                    R.id.action_todoListFragment_to_taskDetailFragment,
                    bundle
                )
            },
            onStatusChange = { task, isChecked ->
                // DEBUT DU FLUX DE MISE A JOUR DU STATUT :
                // L'utilisateur coche/décoche la case -> TodoListFragment réagit et appelle le ViewModel
                viewModel.toggleTaskStatus(task.id, isChecked)
            },
            onDeleteClick = { task ->
                viewModel.deleteTask(task.id)
                Toast.makeText(requireContext(), "Tâche supprimée", Toast.LENGTH_SHORT).show()
            }
        )
        binding.recyclerViewTasks.adapter = adapter
    }

    private fun setupListeners() {
        // Bouton [Add] supérieur conforme à la maquette
        binding.buttonAdd.setOnClickListener {
            val titleText = binding.editTextTaskTitle.text?.toString()?.trim().orEmpty()
            if (titleText.isNotEmpty()) {
                val currentDate = SimpleDateFormat("dd MMM 'à' HH'h'mm", Locale.FRENCH).format(Date())
                viewModel.addTask(
                    title = titleText,
                    description = "Tâche ajoutée rapidement",
                    endDate = currentDate,
                    isDone = false
                )
                binding.editTextTaskTitle.setText("")
                Toast.makeText(requireContext(), "Tâche ajoutée", Toast.LENGTH_SHORT).show()
            } else {
                // Si le champ est vide, naviguer vers le formulaire complet d'ajout
                findNavController().navigate(R.id.action_todoListFragment_to_addTaskFragment)
            }
        }

        // Filtre dynamique quand l'utilisateur saisit dans "task title"
        binding.editTextTaskTitle.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterTasks(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // FloatingActionButton (+) pour ouvrir le formulaire complet
        binding.fabAddTask.setOnClickListener {
            findNavController().navigate(R.id.action_todoListFragment_to_addTaskFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            allTasks = tasks
            filterTasks(binding.editTextTaskTitle.text?.toString().orEmpty())
        }
    }

    private fun filterTasks(query: String) {
        val filtered = if (query.isEmpty()) {
            allTasks
        } else {
            allTasks.filter { it.title.contains(query, ignoreCase = true) }
        }

        adapter.submitList(filtered)
        if (filtered.isEmpty()) {
            binding.textViewEmpty.visibility = View.VISIBLE
        } else {
            binding.textViewEmpty.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}