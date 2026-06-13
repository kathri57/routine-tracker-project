package si.uni_lj.fri.pbd.routinetracker.util

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import java.util.Calendar
import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase
import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine
import si.uni_lj.fri.pbd.routinetracker.data.entity.RoutineExecution

class RoutineEvaluationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    //checks todays routines and stores whether they were completed or missed
    override suspend fun doWork(): Result {
        val context = applicationContext

        //readl the last interval when app was used
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val lastForegroundTime = prefs.getLong("lastForegroundTime", -1L)
        val savedBackgroundTime = prefs.getLong("lastBackgroundTime", -1L)


        if (lastForegroundTime == -1L) {
            return Result.success()
        }
        
        //if app is still in foreground use the current time as the end of the usage interval
        val lastBackgroundTime =
            if (savedBackgroundTime < lastForegroundTime) System.currentTimeMillis()
            else savedBackgroundTime

        val dao = RoutinesDatabase.getDatabase(context).routineDao()
        val routines = dao.getAllRoutines().first()

        val todayStart = getStartOfTodayMillis()
        val todayDayName = getTodayDayName()

        for (routine in routines) {
            if (!routine.days.split(",").map { it.trim() }.contains(todayDayName)) {
                continue
            }

            //convert the routine time range from minutes since midnight to milliseconds
            val routineStart = todayStart + routine.startTime * 60_000L
            val routineEnd = todayStart + routine.endTime * 60_000L

            val overlap = lastForegroundTime < routineEnd && lastBackgroundTime > routineStart
            val todayDate = todayStart
            

            //avoid inserting duplicate execution records for same routine and date
            val exists = dao.executionExistsForDate(routine.id, todayDate)
            if (exists) continue

            val now = System.currentTimeMillis()

            if (overlap) {
                //app was used during the routine period -> completed
                dao.insertExecution(
                    RoutineExecution(
                        routineId = routine.id,
                        date = todayDate,
                        completed = true
                    )
                )
            } else if (now > routineEnd) {
                //the routine period has already passed and no usage overlap was found
                dao.insertExecution(
                    RoutineExecution(
                        routineId = routine.id,
                        date = todayDate,
                        completed = false
                    )
                )
            }
        }

        return Result.success()
    }

    private fun getStartOfTodayMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getTodayDayName(): String {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            Calendar.SUNDAY -> "Sun"
            else -> ""
        }
    }
}