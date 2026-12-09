package com.resqai.data.remote

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class SupabaseSosRowDto(
    val id: String,
    val user_id: String,
    val category: String,
    val message: String,
    val latitude: Double?,
    val longitude: Double?,
    val accuracy_meters: Float?,
    val status: String,
    val idempotency_key: String,
    val created_at: Long,
    val confirmed_at: Long
)

data class SupabaseSyncRowDto(
    val id: String,
    val idempotency_key: String,
    val entity_type: String,
    val entity_id: String,
    val payload_json: String,
    val resolution: String,
    val synced_at: Long
)

data class SupabaseHubRowDto(
    val id: String,
    val name: String,
    val hub_type: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val food_packets: Int,
    val water_liters: Int,
    val medical_kits: Int,
    val capacity_total: Int,
    val capacity_occupied: Int,
    val verified: Boolean,
    val updated_at: Long,
    val is_demo: Boolean
)

/**
 * Direct Supabase PostgREST client for Android (uses public Anon Key + RLS only; never embeds service_role keys).
 */
interface SupabaseRestService {
    @GET("rest/v1/relief_centers")
    suspend fun fetchReliefCenters(
        @Header("apikey") anonKey: String,
        @Header("Authorization") authBearer: String,
        @Query("select") select: String = "*"
    ): Response<List<SupabaseHubRowDto>>

    @Headers("Prefer: resolution=merge-duplicates,return=minimal")
    @POST("rest/v1/sos_alerts?on_conflict=idempotency_key")
    suspend fun upsertSosAlert(
        @Header("apikey") anonKey: String,
        @Header("Authorization") authBearer: String,
        @Body row: SupabaseSosRowDto
    ): Response<Unit>

    @Headers("Prefer: resolution=merge-duplicates,return=minimal")
    @POST("rest/v1/offline_sync_records?on_conflict=idempotency_key")
    suspend fun upsertSyncRecord(
        @Header("apikey") anonKey: String,
        @Header("Authorization") authBearer: String,
        @Body row: SupabaseSyncRowDto
    ): Response<Unit>
}

object SupabaseClientFactory {
    fun create(projectUrl: String): SupabaseRestService {
        val base = if (projectUrl.endsWith("/")) projectUrl else "$projectUrl/"
        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(base)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseRestService::class.java)
    }
}
