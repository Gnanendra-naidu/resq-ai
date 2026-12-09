package com.resqai.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.resqai.ResqApplication
import com.resqai.data.remote.ApiClientFactory
import com.resqai.data.remote.SosRequestDto
import com.resqai.data.remote.SupabaseClientFactory
import com.resqai.data.remote.SupabaseSosRowDto
import com.resqai.data.remote.SupabaseSyncRowDto
import com.resqai.data.remote.SyncPayloadDto
import com.resqai.domain.model.SosDeliveryStatus
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ResqApplication ?: return Result.failure()
        val container = app.container
        val db = container.database
        val prefs = container.preferences

        val session = prefs.sessionFlow.first()
        val baseUrl = prefs.apiBaseUrlFlow.first()
        val (supabaseUrl, supabaseAnon) = prefs.supabaseConfigFlow.first()
        val api = runCatching { ApiClientFactory.create(baseUrl) }.getOrNull()
        val healthOk = api != null && runCatching { api.getHealth().isSuccessful }.getOrDefault(false)

        val supabaseReady = supabaseUrl.startsWith("https://") && supabaseAnon.isNotBlank()
        val supabaseClient = if (supabaseReady) runCatching { SupabaseClientFactory.create(supabaseUrl) }.getOrNull() else null

        if (!healthOk && supabaseClient == null) {
            return Result.retry()
        }

        val tokenHeader = "Bearer ${session?.token ?: ""}"

        // 1. Flush queued offline SOS alerts with idempotency key (Backend first, else direct Supabase)
        val pendingSos = db.sosAlertDao().getPending()
        for (sos in pendingSos) {
            if (session == null) break
            var delivered = false

            if (healthOk && api != null) {
                val response = runCatching {
                    api.submitSos(
                        bearer = tokenHeader,
                        body = SosRequestDto(
                            id = sos.id,
                            category = sos.category,
                            message = sos.message,
                            latitude = sos.latitude,
                            longitude = sos.longitude,
                            accuracyMeters = sos.locationAccuracyMeters,
                            idempotencyKey = "sos-${sos.id}"
                        )
                    )
                }.getOrNull()
                delivered = response?.isSuccessful == true
            } else if (supabaseClient != null) {
                val now = System.currentTimeMillis()
                val sbResp = runCatching {
                    supabaseClient.upsertSosAlert(
                        anonKey = supabaseAnon,
                        authBearer = "Bearer $supabaseAnon",
                        row = SupabaseSosRowDto(
                            id = sos.id,
                            user_id = sos.userId,
                            category = sos.category,
                            message = sos.message,
                            latitude = sos.latitude,
                            longitude = sos.longitude,
                            accuracy_meters = sos.locationAccuracyMeters,
                            status = "DELIVERED_ONLINE",
                            idempotency_key = "sos-${sos.id}",
                            created_at = sos.createdAtEpochMs,
                            confirmed_at = now
                        )
                    )
                }.getOrNull()
                delivered = sbResp?.isSuccessful == true
            }

            if (delivered) {
                db.sosAlertDao().updateStatus(
                    id = sos.id,
                    status = SosDeliveryStatus.DELIVERED_ONLINE.name,
                    confirmedAt = System.currentTimeMillis()
                )
            }
        }

        // 2. Flush queued offline sync records (supply requests, deliveries, etc.)
        val pendingRecords = db.offlineSyncDao().getPending()
        for (record in pendingRecords) {
            if (session == null) break
            var synced = false
            var resolution = "SYNCED"

            if (healthOk && api != null) {
                val resp = runCatching {
                    api.pushSyncRecord(
                        bearer = tokenHeader,
                        body = SyncPayloadDto(
                            idempotencyKey = record.idempotencyKey,
                            entityType = record.entityType,
                            entityId = record.entityId,
                            payloadJson = record.payloadJson
                        )
                    )
                }.getOrNull()
                if (resp?.isSuccessful == true) {
                    synced = true
                    resolution = resp.body()?.resolution ?: "SYNCED"
                }
            } else if (supabaseClient != null) {
                val sbResp = runCatching {
                    supabaseClient.upsertSyncRecord(
                        anonKey = supabaseAnon,
                        authBearer = "Bearer $supabaseAnon",
                        row = SupabaseSyncRowDto(
                            id = record.id,
                            idempotency_key = record.idempotencyKey,
                            entity_type = record.entityType,
                            entity_id = record.entityId,
                            payload_json = record.payloadJson,
                            resolution = "SYNCED",
                            synced_at = System.currentTimeMillis()
                        )
                    )
                }.getOrNull()
                if (sbResp?.isSuccessful == true) {
                    synced = true
                    resolution = "SUPABASE_SYNCED"
                }
            }

            if (synced) {
                db.offlineSyncDao().updateStatus(
                    id = record.id,
                    status = resolution,
                    retries = record.retryCount,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                db.offlineSyncDao().updateStatus(
                    id = record.id,
                    status = "PENDING",
                    retries = record.retryCount + 1,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }

        prefs.setLastSyncEpoch(System.currentTimeMillis())
        return Result.success()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "resq_periodic_sync"
        private const val ONESHOT_WORK_NAME = "resq_immediate_sync"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueImmediate(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                ONESHOT_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
