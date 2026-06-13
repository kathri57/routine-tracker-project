package si.uni_lj.fri.pbd.routinetracker.rest

// response model for OpenWeather API
// maps weather condition list and main weather information from JSON
data class WeatherResponse(
    val weather: List<WeatherCondition>,
    val main: MainWeather
)


// represents weather condition returned by api
data class WeatherCondition(
    val main: String
)

// contains main weather values such as temperature
data class MainWeather(
    val temp: Float
)