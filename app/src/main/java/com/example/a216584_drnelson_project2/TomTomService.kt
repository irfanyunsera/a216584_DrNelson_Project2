package com.example.a216584_drnelson_project2

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ===================================================
// 1. MODEL DATA JSON (Kalkulator Laluan TomTom Asal Kau - KEKAL)
// ===================================================
data class TomTomResponse(
    val routes: List<TomTomRoute>
)

data class TomTomRoute(
    val summary: RouteSummary
)

data class RouteSummary(
    val lengthInMeters: Int,
    val travelTimeInSeconds: Int
)

// ===================================================
// 🛠️ MODEL DATA JSON BAHARU: Open-Meteo Weather API
// ===================================================
data class WeatherResponse(
    val current: CurrentWeather? = null
)

data class CurrentWeather(
    val temperature_2m: Double? = null,
    val weather_code: Int? = null
)

// ===================================================
// 2. INTERFACE UNTUK ENDPOINT API
// ===================================================
interface TomTomApiService {
    // Fungsi asal routing kau (Kekal tanpa ubah apa-apa)
    @GET("routing/1/calculateRoute/{locations}/json")
    suspend fun calculateRoute(
        @Path("locations") locations: String,
        @Query("key") apiKey: String,
        @Query("travelMode") travelMode: String = "bus"
    ): TomTomResponse

    // 🛠️ FUNGSI BAHARU: Mengambil cuaca live destinasi dari internet secara dinamik (TANPA API KEY)
    @GET("https://api.open-meteo.com/v1/forecast")
    suspend fun getLiveWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m,weather_code"
    ): WeatherResponse
}

// ===================================================
// 3. RETROFIT CLIENT SINGLETON (Kekal tanpa ubah)
// ===================================================
object TomTomClient {
    private const val BASE_URL = "https://api.tomtom.com/"

    val service: TomTomApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TomTomApiService::class.java)
    }
}