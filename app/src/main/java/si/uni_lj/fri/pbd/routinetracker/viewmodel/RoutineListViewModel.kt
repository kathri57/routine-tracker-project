package si.uni_lj.fri.pbd.routinetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import si.uni_lj.fri.pbd.routinetracker.repository.RoutineRepository

class RoutineListViewModel(
    private val repository: RoutineRepository
) : ViewModel() {

    val routines = repository.routineListItems.asLiveData()
}