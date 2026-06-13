package si.uni_lj.fri.pbd.routinetracker.rest

import retrofit2.http.GET
import retrofit2.http.Query

// defines OpenWeather API endpoints used by Retrofit
interface RestAPI {

    // sends a get request to the "weather" endpoint
    // city name, api key and metric units are passed as query parameters
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") location: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherResponse
}