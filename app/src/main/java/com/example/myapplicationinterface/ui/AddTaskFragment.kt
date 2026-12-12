package com.example.myapplicationinterface.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.myapplicationinterface.databinding.FragmentAddTaskBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskFragment : Fragment() {

    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val selectedCalendar: Calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupStatusSpinner()
        setupDatePicker()
        setupSaveButton()
    }

    private fun setupStatusSpinner() {
        val statusOptions = arrayOf("non fait", "done")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            statusOptions
        )
        binding.spinnerStatus.setAdapter(adapter)
        // Statut par défaut : "non fait"
        binding.spinnerStatus.setText(statusOptions[0], false)
    }

    private fun setupDatePicker() {
        val updateDateText = {
            val format = SimpleDateFormat("dd MMM 'à' HH'h'mm", Locale.FRENCH)
            binding.editTextEndDate.setText(format.format(selectedCalendar.time))
        }

        val showDateTimePicker = {
            val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
                selectedCalendar.set(Calendar.YEAR, year)
                selectedCalendar.set(Calendar.MONTH, month)
                selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        selectedCalendar.set(Calendar.MINUTE, minute)
                        updateDateText()
                    },
                    selectedCalendar.get(Calendar.HOUR_OF_DAY),
                    selectedCalendar.get(Calendar.MINUTE),
                    true
                ).show()
            }

            DatePickerDialog(
                requireContext(),
                dateSetListener,
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.buttonPickDate.setOnClickListener { showDateTimePicker() }
        binding.editTextEndDate.setOnClickListener { showDateTimePicker() }

        // Date initiale par défaut
        updateDateText()
    }

    private fun setupSaveButton() {
        binding.buttonSaveTask.setOnClickListener {
            val title = binding.editTextTitle.text?.toString()?.trim().orEmpty()
            val description = binding.editTextDescription.text?.toString()?.trim().orEmpty()
            val endDate = binding.editTextEndDate.text?.toString()?.trim().orEmpty()
            val statusString = binding.spinnerStatus.text?.toString()?.trim().orEmpty()

            if (title.isEmpty()) {
                binding.editTextTitle.error = "Le titre est obligatoire"
                return@setOnClickListener
            }

            val isDone = statusString.equals("done", ignoreCase = true)

            // Ajout de la tâche via ViewModel
            viewModel.addTask(
                title = title,
                description = description,
                endDate = endDate,
                isDone = isDone
            )

            Toast.makeText(requireContext(), "Tâche enregistrée avec succès", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}