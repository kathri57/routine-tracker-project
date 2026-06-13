package si.uni_lj.fri.pbd.routinetracker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase
import si.uni_lj.fri.pbd.routinetracker.repository.RoutineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
class NotificationReceiver : BroadcastReceiver(){

    companion object {
        const val CHANNEL_ID="routine_notifications"
        const val EXTRA_ROUTINE_ID="routine_id"
        const val EXTRA_ROUTINE_NAME="routine_name"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val routineId = intent.getLongExtra(EXTRA_ROUTINE_ID, -1)
        val routineName = intent.getStringExtra(EXTRA_ROUTINE_NAME) ?: "Routine"

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val suggestion = if (routineId != -1L) {
                    try {
                        val dao = RoutinesDatabase.getDatabase(context.applicationContext).routineDao()
                        val repository = RoutineRepository(dao, context.applicationContext)
                        repository.buildRoutineContext(routineId).suggestion
                    } catch (e: Exception) {
                        "$routineName is starting soon!"
                    }
                } else {
                    "$routineName is starting soon!"
                }

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    putExtra(EXTRA_ROUTINE_ID, routineId)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }

                val pendingIntent = PendingIntent.getActivity(
                    context, routineId.toInt(), openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Routine Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)

                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle("Upcoming Routine: $routineName")
                    .setContentText(suggestion)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(suggestion))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build()

                notificationManager.notify(routineId.toInt(), notification)

            } catch (e: Exception) {
                android.util.Log.e("NotificationReceiver", "Error", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}