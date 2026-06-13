package si.uni_lj.fri.pbd.routinetracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "routine_execution",
    foreignKeys = [
        ForeignKey(
            entity = Routine::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RoutineExecution(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val routineId: Int,
    val date: Long,
    val completed: Boolean
)