package com.example.data.network

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val status: String,
    val service: String,
    val version: String,
    val database: String,
    val timestamp: String,
    val environment: String
)

@JsonClass(generateAdapter = true)
data class TelemetryPayload(
    val deviceId: String = "ESP32-SMARTMETER-01",
    val activePowerKw: Double,
    val voltage: Double,
    val powerFactor: Double,
    val solarPvKw: Double
)

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    val status: String,
    val modelVersion: String,
    val forecastHours: List<Double>,
    val predictedPeakHour: Int,
    val recommendedOffPeakWindow: String
)

interface BackendApi {
    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("api/energy/telemetry")
    suspend fun sendTelemetry(@Body payload: TelemetryPayload): Response<Unit>

    @GET("api/forecast")
    suspend fun getMlForecast(): Response<ForecastResponse>
}
