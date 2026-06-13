package si.uni_lj.fri.pbd.routinetracker.rest

// simplified weather model used inside the application
// stores only temperature and weather condition text
data class WeatherData(
    val temperature: Float,
    val conditions: String
)