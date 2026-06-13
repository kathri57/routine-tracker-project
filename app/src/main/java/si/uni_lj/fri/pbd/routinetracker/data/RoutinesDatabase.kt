package si.uni_lj.fri.pbd.routinetracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import si.uni_lj.fri.pbd.routinetracker.data.dao.RoutineDao
import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine
import si.uni_lj.fri.pbd.routinetracker.data.entity.RoutineExecution

@Database(
    entities = [Routine::class, RoutineExecution::class],
    version = 1
)
abstract class RoutinesDatabase : RoomDatabase() {
	
    //provides access to routine-related db operations
    abstract fun routineDao(): RoutineDao

    companion object {
        //volatile ensures that value of instance is always up to date, visible to all threads
        @Volatile
        private var INSTANCE: RoutinesDatabase? = null

        fun getDatabase(context: Context): RoutinesDatabase {
            return INSTANCE ?: synchronized(this) {
                //if database doesnt exist, it is created
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RoutinesDatabase::class.java,
                    "routines_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
