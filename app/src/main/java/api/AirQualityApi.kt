package api

import retrofit2.http.GET
import retrofit2.http.Query

interface AirQualityApi {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String = "pm10,pm2_5,uv_index"
    ): AirQualityResponse
}

data class AirQualityResponse(
    val hourly: HourlyAirQuality
)

data class HourlyAirQuality(
    val time: List<String>,
    val pm10: List<Double>,
    val pm2_5: List<Double>,
    val uv_index: List<Double>
)