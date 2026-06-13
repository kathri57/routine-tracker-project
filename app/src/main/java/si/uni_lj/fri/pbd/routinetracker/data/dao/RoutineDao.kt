package si.uni_lj.fri.pbd.routinetracker.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine
import si.uni_lj.fri.pbd.routinetracker.data.entity.RoutineExecution
import si.uni_lj.fri.pbd.routinetracker.ui.RoutineListItem
@Dao
interface RoutineDao {

    @Insert
    suspend fun insertRoutine(routine: Routine): Long

    @Update
    suspend fun updateRoutine(routine: Routine)

    @Delete
    suspend fun deleteRoutine(routine: Routine)

    @Query("DELETE FROM routines")
    suspend fun deleteAllRoutines()
    
    //retrieve all routines ad reactive flow
    @Query("SELECT * FROM routines ORDER BY startTime ASC")
    fun getAllRoutines(): Flow<List<Routine>>


    //retrieves a single routine by its id
    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineById(id: Int): Routine?


    @Insert
    suspend fun insertExecution(execution: RoutineExecution): Long
    
    //for specific routine
    @Query("SELECT * FROM routine_execution WHERE routineId = :routineId ORDER BY date DESC")
    fun getExecutionsForRoutine(routineId: Int): Flow<List<RoutineExecution>>

    //return the most recent execution of routine, emit updates automatically
    @Query("""
        SELECT * FROM routine_execution
        WHERE routineId = :routineId
        ORDER BY date DESC
        LIMIT 1
    """)
    fun getLastExecution(routineId: Int): Flow<RoutineExecution?>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM routine_execution
            WHERE routineId = :routineId AND date = :date
        )
    """)
    suspend fun executionExistsForDate(routineId: Int, date: Long): Boolean

    @Query("""
        SELECT * FROM routine_execution
        WHERE routineId = :routineId AND date = :date
        LIMIT 1
    """)
    suspend fun getExecutionForDate(routineId: Int, date: Long): RoutineExecution?

    @Query("""
        SELECT r.id, r.name, r.type, r.startTime, r.endTime, r.days, r.notificationsEnabled,
               (
                   SELECT re.completed
                   FROM routine_execution re
                   WHERE re.routineId = r.id
                   ORDER BY re.date DESC
                   LIMIT 1
               ) AS lastCompleted
        FROM routines r
        ORDER BY r.startTime ASC
    """)
    fun getRoutineListItems(): Flow<List<RoutineListItem>>
}
