package com.resqai.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class BackendHealthDto(
    val status: String,
    val aiConfigured: Boolean,
    val weatherConfigured: Boolean,
    val supabaseConfigured: Boolean = false,
    val database: String,
    val timestamp: String
)

data class LoginRequestDto(val email: String, val password: String)
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val roleCode: String,
    val district: String
)

data class AuthResponseDto(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val roleCode: String,
    val district: String
)

data class SosRequestDto(
    val id: String,
    val category: String,
    val message: String,
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float?,
    val idempotencyKey: String
)

data class SosResponseDto(
    val id: String,
    val status: String,
    val confirmedAt: String
)

data class AssistantQueryDto(
    val question: String,
    val language: String,
    val contextDistrict: String?
)

data class AssistantReplyDto(
    val answer: String,
    val modeUsed: String,
    val aiConnected: Boolean,
    val references: List<String>
)

data class SyncPayloadDto(
    val idempotencyKey: String,
    val entityType: String,
    val entityId: String,
    val payloadJson: String
)

data class SyncAckDto(
    val accepted: Boolean,
    val idempotencyKey: String,
    val resolution: String
)

interface ResqApiService {
    @GET("health")
    suspend fun getHealth(): Response<BackendHealthDto>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): Response<AuthResponseDto>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): Response<AuthResponseDto>

    @POST("sos")
    suspend fun submitSos(
        @Header("Authorization") bearer: String,
        @Body body: SosRequestDto
    ): Response<SosResponseDto>

    @POST("assistant/query")
    suspend fun queryAssistant(
        @Header("Authorization") bearer: String,
        @Body body: AssistantQueryDto
    ): Response<AssistantReplyDto>

    @POST("sync")
    suspend fun pushSyncRecord(
        @Header("Authorization") bearer: String,
        @Body body: SyncPayloadDto
    ): Response<SyncAckDto>

    @GET("weather")
    suspend fun getWeather(@Query("city") city: String): Response<Map<String, Any>>
}

object ApiClientFactory {
    fun create(baseUrl: String): ResqApiService {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ResqApiService::class.java)
    }
}
