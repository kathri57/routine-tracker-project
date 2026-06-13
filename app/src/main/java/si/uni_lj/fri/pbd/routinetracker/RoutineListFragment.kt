package si.uni_lj.fri.pbd.routinetracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase
import si.uni_lj.fri.pbd.routinetracker.repository.RoutineRepository
import si.uni_lj.fri.pbd.routinetracker.viewmodel.RoutineListViewModel
import si.uni_lj.fri.pbd.routinetracker.viewmodel.RoutineViewModelFactory
import si.uni_lj.fri.pbd.routinetracker.databinding.FragmentRoutineListBinding
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import si.uni_lj.fri.pbd.routinetracker.util.RoutineEvaluationWorker
class RoutineListFragment : Fragment() {

    private var _binding: FragmentRoutineListBinding?=null
    private val binding get()=_binding!!
    private lateinit var viewModel: RoutineListViewModel
    private lateinit var repository: RoutineRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding=FragmentRoutineListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        // create DAO, repository, and ViewModel factory
        val dao = RoutinesDatabase.getDatabase(requireContext()).routineDao()
        repository = RoutineRepository(dao, requireContext().applicationContext)
        val factory = RoutineViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[RoutineListViewModel::class.java]


        viewModel.routines.observe(viewLifecycleOwner) { routines ->

            binding.composeView.setContent {

                si.uni_lj.fri.pbd.routinetracker.ui.compose.RoutineListScreen(
                    routines = routines,

                    onRoutineClick = { item ->
                        val action = RoutineListFragmentDirections
                            .actionRoutineListFragmentToRoutineDetailsFragment(item.id.toLong())

                        findNavController().navigate(action)
                    },

                    onAddRoutine = {
                        val action = RoutineListFragmentDirections
                            .actionRoutineListFragmentToAddEditRoutineFragment(routineId = -1L)

                        findNavController().navigate(action)
                    },

                    onCheckExecution = {
                        val request =
                            OneTimeWorkRequestBuilder<RoutineEvaluationWorker>().build()

                        WorkManager.getInstance(requireContext()).enqueue(request)
                    }
                )
            }
        }
    }

    override fun onDestroyView(){
        super.onDestroyView()
        _binding=null
    }
}