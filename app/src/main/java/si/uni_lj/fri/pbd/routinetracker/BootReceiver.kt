package si.uni_lj.fri.pbd.routinetracker


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // get all routines from Room database and reschedule notifications
            val dao = RoutinesDatabase.getDatabase(context).routineDao()
            runBlocking {
                val routines = dao.getAllRoutines().first()
                for (routine in routines) {
                    NotificationScheduler.scheduleNotification(context, routine)
                }
            }
        }
    }
}