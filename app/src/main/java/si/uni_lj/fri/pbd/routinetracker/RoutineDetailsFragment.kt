package si.uni_lj.fri.pbd.routinetracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase
import si.uni_lj.fri.pbd.routinetracker.databinding.FragmentRoutineDetailsBinding
import si.uni_lj.fri.pbd.routinetracker.repository.RoutineRepository
import si.uni_lj.fri.pbd.routinetracker.viewmodel.RoutineDetailViewModel
import si.uni_lj.fri.pbd.routinetracker.viewmodel.RoutineViewModelFactory

class RoutineDetailsFragment : Fragment() {

    private var _binding: FragmentRoutineDetailsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RoutineDetailViewModel
    private lateinit var executionAdapter: RoutineExecutionAdapter
    private val args: RoutineDetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoutineDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dao = RoutinesDatabase.getDatabase(requireContext()).routineDao()
        val repository = RoutineRepository(dao, requireContext().applicationContext)
        val factory = RoutineViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[RoutineDetailViewModel::class.java]

        // set up RecyclerView for execution history
        executionAdapter = RoutineExecutionAdapter()
        binding.rvExecutionHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvExecutionHistory.adapter = executionAdapter

        // load routine details using the routine ID from navigation arguments
        viewModel.loadRoutine(args.routineId.toInt())

        viewModel.loadRoutineContext(args.routineId)

        viewModel.routineContext.observe(viewLifecycleOwner) { context ->
            binding.tvRoutineSuggestion.text =
                context?.suggestion ?: "Suggestion unavailable"
        }

        // observe selected routine and update UI when data changes
        viewModel.routine.observe(viewLifecycleOwner) { routine ->
            if (routine == null) {
                findNavController().popBackStack()
                return@observe
            }

            binding.tvRoutineName.text = routine.name
            binding.tvRoutineType.text = routine.type

            val startH = (routine.startTime / 60).toInt()
            val startM = (routine.startTime % 60).toInt()
            val endH = (routine.endTime / 60).toInt()
            val endM = (routine.endTime % 60).toInt()

            binding.tvRoutineTime.text =
                "%02d:%02d - %02d:%02d".format(startH, startM, endH, endM)

            binding.tvRoutineDays.text = routine.days
            binding.tvRoutineNotifications.text =
                if (routine.notificationsEnabled) "Notifications: On" else "Notifications: Off"

            binding.btnEditRoutine.setOnClickListener {
                val action = RoutineDetailsFragmentDirections
                    .actionRoutineDetailsFragmentToAddEditRoutineFragment(routine.id.toLong())
                findNavController().navigate(action)
            }

            // show confirmation dialog before deleting the routine
            binding.btnDeleteRoutine.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Delete Routine")
                    .setMessage("Are you sure you want to delete '${routine.name}'?")
                    .setPositiveButton("Delete") { _, _ ->
                        NotificationScheduler.cancelNotification(requireContext(), routine)
                        viewLifecycleOwner.lifecycleScope.launch {
                            repository.deleteRoutine(routine)
                        }
                        findNavController().popBackStack()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }

        viewModel.getExecutions(args.routineId.toInt()).observe(viewLifecycleOwner) { executions ->
            executionAdapter.submitList(executions)
            binding.tvNoHistory.visibility =
                if (executions.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}