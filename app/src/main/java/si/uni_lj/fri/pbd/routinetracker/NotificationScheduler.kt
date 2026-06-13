package si.uni_lj.fri.pbd.routinetracker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.preference.PreferenceManager
import java.util.Calendar
import android.os.Build

import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine

 //Schedules and cancels notifications for routines using AlarmManager.
 // One alarm is scheduled per day the routine is active.

object NotificationScheduler {

    fun scheduleNotification(context: Context, routine: Routine) {
        // dont schedule if notifications are disabled for this routine
        if (!routine.notificationsEnabled){
            cancelNotification(context, routine)
            return
        }

        val prefs=PreferenceManager.getDefaultSharedPreferences(context)
        val globalEnabled=prefs.getBoolean("notifications_enabled", true)
        if (!globalEnabled){
            cancelNotification(context, routine)
            return
        }

        // get advance time in minutes from settings (default 10 minutes)
        val advanceMinutes=prefs.getString("advance_time", "10")?.toLongOrNull() ?: 10L

        val alarmManager=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val days=routine.days.split(",")

        for (day in days){
            val dayOfWeek=getDayOfWeek(day)
            if (dayOfWeek==-1) continue

            // calculate trigger time: routine start time minus advance minutes
            val calendar=Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, dayOfWeek)
                set(Calendar.HOUR_OF_DAY, (routine.startTime / 60).toInt())
                set(Calendar.MINUTE, (routine.startTime % 60).toInt())
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, -advanceMinutes.toInt())

                // if time already passed this week, schedule for next week
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.WEEK_OF_YEAR, 1)
                }
            }

            val requestCode=(routine.id * 10 + dayOfWeek).toInt()

            val intent=Intent(context, NotificationReceiver::class.java).apply {
                putExtra(NotificationReceiver.EXTRA_ROUTINE_ID, routine.id.toLong())
                putExtra(NotificationReceiver.EXTRA_ROUTINE_NAME, routine.name)
            }

            val pendingIntent=PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Android 12+ requires permission for scheduling exact alarms
            // if the app is not allowed to schedule them, skip notification scheduling
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    return
                }
            }

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    // cancel all scheduled alarms for a given routine
    fun cancelNotification(context: Context, routine: Routine) {
        val alarmManager=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val days=routine.days.split(",")

        for (day in days) {
            val dayOfWeek=getDayOfWeek(day)
            if (dayOfWeek==-1) continue

            // must use same requestCode as in scheduleNotification
            val requestCode=(routine.id * 10 + dayOfWeek).toInt()

            val intent=Intent(context, NotificationReceiver::class.java)
            val pendingIntent=PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)
        }
    }

    // convert day string to calendar day constant
    private fun getDayOfWeek(day: String): Int {
        return when (day.trim()){
            "Mon"->Calendar.MONDAY
            "Tue"->Calendar.TUESDAY
            "Wed"->Calendar.WEDNESDAY
            "Thu"->Calendar.THURSDAY
            "Fri"->Calendar.FRIDAY
            "Sat"->Calendar.SATURDAY
            "Sun"->Calendar.SUNDAY
            else->-1
        }
    }
}