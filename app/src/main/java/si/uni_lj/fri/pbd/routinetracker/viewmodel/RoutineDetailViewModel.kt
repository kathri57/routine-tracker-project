package si.uni_lj.fri.pbd.routinetracker.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine
import si.uni_lj.fri.pbd.routinetracker.data.entity.RoutineExecution
import si.uni_lj.fri.pbd.routinetracker.repository.RoutineRepository
import si.uni_lj.fri.pbd.routinetracker.data.RoutineContext

class RoutineDetailViewModel(
    private val repository: RoutineRepository
) : ViewModel() {

    // holds the currently loaded routine
    val routine = MutableLiveData<Routine?>()

    // load a single routine by id and post it to LiveData
    fun loadRoutine(id: Int) {
        viewModelScope.launch {
            routine.postValue(repository.getRoutineById(id))
        }
    }

    val routineContext = MutableLiveData<RoutineContext?>()

    fun loadRoutineContext(routineId: Long) {
        viewModelScope.launch {
            routineContext.postValue(repository.buildRoutineContext(routineId))
        }
    }
    fun getExecutions(id: Int) =
        repository.getExecutions(id).asLiveData()

    fun getLastExecution(id: Int) =
        repository.getLastExecution(id).asLiveData()

    suspend fun insertRoutine(r: Routine): Long {
        return repository.insertRoutine(r)
    }

    fun updateRoutine(r: Routine) {
        viewModelScope.launch { repository.updateRoutine(r) }
    }

    fun deleteRoutine(r: Routine) {
        viewModelScope.launch { repository.deleteRoutine(r) }
    }
    fun insertExecution(execution: RoutineExecution) {
        viewModelScope.launch {
            repository.insertExecution(execution)
        }
    }
}