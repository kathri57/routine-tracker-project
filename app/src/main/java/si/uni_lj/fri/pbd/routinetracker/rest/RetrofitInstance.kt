package si.uni_lj.fri.pbd.routinetracker.rest

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// singleton object responsible for configuring Retrofit and API access
object RetrofitInstance {

    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
    const val API_KEY = "cf766b2255008094c73d3a944336f251"

    // interceptor used for logging HTTP requests and responses
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttp client with logging support
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // lazily initialized Retrofit API instance
    val api: RestAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RestAPI::class.java)
    }
}