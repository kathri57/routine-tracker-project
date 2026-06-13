package si.uni_lj.fri.pbd.routinetracker.ui

import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine

data class RoutineListItem(
    val id: Int,
    val name: String,
    val type: String,
    val startTime: Long,
    val endTime: Long,
    val days: String,
    val notificationsEnabled: Boolean,
    val lastCompleted: Boolean?
) {
    fun toRoutine(): Routine {
        return Routine(
            id = id,
            name = name,
            type = type,
            startTime = startTime,
            endTime = endTime,
            days = days,
            notificationsEnabled = notificationsEnabled
        )
    }
}