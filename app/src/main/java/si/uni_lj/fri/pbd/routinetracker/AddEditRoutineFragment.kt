package si.uni_lj.fri.pbd.routinetracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase
import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine
import si.uni_lj.fri.pbd.routinetracker.repository.RoutineRepository
import si.uni_lj.fri.pbd.routinetracker.viewmodel.RoutineDetailViewModel
import si.uni_lj.fri.pbd.routinetracker.viewmodel.RoutineViewModelFactory
import si.uni_lj.fri.pbd.routinetracker.databinding.FragmentAddEditRoutineBinding

class AddEditRoutineFragment : Fragment() {

    private var _binding: FragmentAddEditRoutineBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RoutineDetailViewModel
    private val args: AddEditRoutineFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditRoutineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dao = RoutinesDatabase.getDatabase(requireContext()).routineDao()
        val repository = RoutineRepository(dao, requireContext().applicationContext)
        val factory = RoutineViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory).get(RoutineDetailViewModel::class.java)

        val types = arrayOf("Study", "Exercise", "Socialise")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRoutineType.adapter = adapter

        // if editing existing routine, observe and populate fields
        if (args.routineId != -1L) {
            viewModel.loadRoutine(args.routineId.toInt())
            viewModel.routine.observe(viewLifecycleOwner) { routine ->
                routine?.let { populateFields(it, types) }
            }
        }

        binding.btnSaveRoutine.setOnClickListener {
            saveRoutine()
        }
    }

    private fun populateFields(routine: Routine, types: Array<String>) {
        binding.etRoutineName.setText(routine.name)
        val typeIndex = types.indexOf(routine.type)
        if (typeIndex >= 0) binding.spinnerRoutineType.setSelection(typeIndex)

        // startTime and endTime stored as minutes since midnight
        binding.timePickerStart.hour = (routine.startTime / 60).toInt()
        binding.timePickerStart.minute = (routine.startTime % 60).toInt()
        binding.timePickerEnd.hour = (routine.endTime / 60).toInt()
        binding.timePickerEnd.minute = (routine.endTime % 60).toInt()

        val days = routine.days.split(",")
        binding.cbMon.isChecked = days.contains("Mon")
        binding.cbTue.isChecked = days.contains("Tue")
        binding.cbWed.isChecked = days.contains("Wed")
        binding.cbThu.isChecked = days.contains("Thu")
        binding.cbFri.isChecked = days.contains("Fri")
        binding.cbSat.isChecked = days.contains("Sat")
        binding.cbSun.isChecked = days.contains("Sun")
        binding.switchNotifications.isChecked = routine.notificationsEnabled
    }

    private fun saveRoutine() {
        val name = binding.etRoutineName.text.toString().trim()
        val type = binding.spinnerRoutineType.selectedItem.toString()
        val startHour = binding.timePickerStart.hour
        val startMinute = binding.timePickerStart.minute
        val endHour = binding.timePickerEnd.hour
        val endMinute = binding.timePickerEnd.minute

        val startTime = (startHour * 60 + startMinute).toLong()
        val endTime = (endHour * 60 + endMinute).toLong()

        val selectedDays = mutableListOf<String>()
        if (binding.cbMon.isChecked) selectedDays.add("Mon")
        if (binding.cbTue.isChecked) selectedDays.add("Tue")
        if (binding.cbWed.isChecked) selectedDays.add("Wed")
        if (binding.cbThu.isChecked) selectedDays.add("Thu")
        if (binding.cbFri.isChecked) selectedDays.add("Fri")
        if (binding.cbSat.isChecked) selectedDays.add("Sat")
        if (binding.cbSun.isChecked) selectedDays.add("Sun")

        val notificationsEnabled = binding.switchNotifications.isChecked

        if (name.isEmpty()) {
            binding.etRoutineName.error = "Enter a routine name"
            return
        }
        if (endTime <= startTime) {
            Toast.makeText(requireContext(), "End time must be after start time on the same day", Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedDays.isEmpty()) {
            Toast.makeText(requireContext(), "Select at least one day", Toast.LENGTH_SHORT).show()
            return
        }

        val routine = Routine(
            id = if (args.routineId != -1L) args.routineId.toInt() else 0,
            name = name,
            type = type,
            startTime = startTime,
            endTime = endTime,
            days = selectedDays.joinToString(","),
            notificationsEnabled = notificationsEnabled
        )

        viewLifecycleOwner.lifecycleScope.launch {
            if (args.routineId != -1L) {
                viewModel.updateRoutine(routine)
                NotificationScheduler.cancelNotification(requireContext(), routine)
                NotificationScheduler.scheduleNotification(requireContext(), routine)
                Toast.makeText(requireContext(), "Routine updated!", Toast.LENGTH_SHORT).show()
            } else {
                val newId = viewModel.insertRoutine(routine).toInt()
                val savedRoutine = routine.copy(id = newId)
                NotificationScheduler.scheduleNotification(requireContext(), savedRoutine)
                Toast.makeText(requireContext(), "Routine saved!", Toast.LENGTH_SHORT).show()
            }
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}