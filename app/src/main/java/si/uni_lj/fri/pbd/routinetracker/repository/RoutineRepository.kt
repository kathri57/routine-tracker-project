package si.uni_lj.fri.pbd.routinetracker.repository

import android.content.Context
import androidx.preference.PreferenceManager
import kotlinx.coroutines.flow.Flow
import si.uni_lj.fri.pbd.routinetracker.data.RoutineContext
import si.uni_lj.fri.pbd.routinetracker.data.dao.RoutineDao
import si.uni_lj.fri.pbd.routinetracker.data.entity.Routine
import si.uni_lj.fri.pbd.routinetracker.data.entity.RoutineExecution
import si.uni_lj.fri.pbd.routinetracker.data.sensor.LightSensorReader
import si.uni_lj.fri.pbd.routinetracker.rest.RetrofitInstance
import si.uni_lj.fri.pbd.routinetracker.rest.WeatherData
import si.uni_lj.fri.pbd.routinetracker.ui.RoutineListItem

// Repository layer that abstracts access to the data source (DAO)
// and provides a clean API for the rest of the app
class RoutineRepository(
    private val dao: RoutineDao,
    private val context: Context
) {

    // flow that emits the list of all routines from the database
    val allRoutines: Flow<List<Routine>> = dao.getAllRoutines()
    val routineListItems: Flow<List<RoutineListItem>> = dao.getRoutineListItems()

    // inserts a new routine into the database and returns its generated ID
    suspend fun insertRoutine(routine: Routine): Long = dao.insertRoutine(routine)

    suspend fun updateRoutine(routine: Routine) = dao.updateRoutine(routine)

    // retrieves a routine by its ID
    suspend fun getRoutineById(id: Int): Routine? = dao.getRoutineById(id)

    suspend fun deleteRoutine(routine: Routine) = dao.deleteRoutine(routine)

    // deletes all routines from the database
    suspend fun deleteAllRoutines() = dao.deleteAllRoutines()

    // inserts a routine execution - when a routine is completed
    // returns the generated ID
    suspend fun insertExecution(execution: RoutineExecution): Long =
        dao.insertExecution(execution)

    // returns all executions for a specific routine as a Flow
    fun getExecutions(routineId: Int) =
        dao.getExecutionsForRoutine(routineId)

    // returns the most recent execution for a routine
    fun getLastExecution(routineId: Int) =
        dao.getLastExecution(routineId)

    // checks if an execution already exists for a given routine and date
    suspend fun executionExistsForDate(routineId: Int, date: Long): Boolean =
        dao.executionExistsForDate(routineId, date)

    // retrieves execution for a specific routine on a specific date (if exists)
    suspend fun getExecutionForDate(routineId: Int, date: Long): RoutineExecution? =
        dao.getExecutionForDate(routineId, date)

    // queries the OpenWeather API and maps the API response to WeatherData
    suspend fun getWeather(location: String): WeatherData {
        val response = RetrofitInstance.api.getCurrentWeather(
            location = location,
            apiKey = RetrofitInstance.API_KEY
        )

        return WeatherData(
            temperature = response.main.temp,
            conditions = response.weather.firstOrNull()?.main ?: "Unknown"
        )
    }

    // builds the full context for a routine: routine data, weather, light level and suggestion
    suspend fun buildRoutineContext(routineId: Long): RoutineContext {
        val routine = dao.getRoutineById(routineId.toInt())
            ?: throw IllegalArgumentException("Routine not found")

        val prefs = PreferenceManager.getDefaultSharedPreferences(context)

        val location = prefs.getString("city", "Ljubljana, Slovenia")
            ?.takeIf { it.isNotBlank() }
            ?: "Ljubljana, Slovenia"

        val weather = try {
            getWeather(location)
        } catch (e: Exception) {
            null
        }

        val lightLux = try {
            LightSensorReader(context).readOnce()
        } catch (e: Exception) {
            -1f
        }

        val suggestion = buildSuggestion(routine, weather, lightLux)

        return RoutineContext(
            routine = routine,
            weatherData = weather,
            lightLux = lightLux,
            suggestion = suggestion
        )
    }

    // creates a suggestion based on the routine type, weather data and light sensor value
    private fun buildSuggestion(
        routine: Routine,
        weather: WeatherData?,
        lightLux: Float
    ): String {
        return when (routine.type.lowercase()) {
            "study" -> {
                if (lightLux > 500f || lightLux in 0f..50f) {
                    "Consider adjusting the light for better focus"
                } else {
                    "Get ready for some productive studying"
                }
            }

            "exercise" -> {
                val temperature = weather?.temperature
                if (temperature != null && (temperature > 30f || temperature < 5f)) {
                    "Consider indoor exercise"
                } else {
                    "Consider outdoor exercise"
                }
            }

            "socialise" -> {
                val conditions = weather?.conditions?.lowercase() ?: ""
                if (conditions.contains("rain") || conditions.contains("snow")) {
                    "Consider attending an indoor event, for instance, going to a theatre"
                } else {
                    "Consider organising a picnic."
                }
            }

            else -> "Get ready for your routine"
        }
    }
}