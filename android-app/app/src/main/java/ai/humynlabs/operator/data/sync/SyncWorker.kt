package ai.humynlabs.operator.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ai.humynlabs.operator.HumynApp
import ai.humynlabs.operator.data.api.MountEventCreate
import ai.humynlabs.operator.data.api.SdTagEventCreate
import kotlinx.serialization.json.Json

/**
 * Drains the outbox: for each unsynced PendingEvent, POSTs it to the right endpoint
 * and stamps the remote ID back into the row on success.
 *
 * Failure handling:
 * - Network / 5xx → `Result.retry()` (WorkManager backs off and reruns)
 * - 4xx (validation error from server) → marks `lastError` and continues
 */
class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    private val app = appContext.applicationContext as HumynApp
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override suspend fun doWork(): Result {
        val dao = app.database.pendingEventDao()
        val pending = dao.getUnsynced()
        var transientFailure = false

        for (event in pending) {
            try {
                val remoteId: String = when (event.eventType) {
                    EVENT_TYPE_MOUNT -> {
                        val req = json.decodeFromString<MountEventCreate>(event.payloadJson)
                        // Pass localId as Idempotency-Key — server dedupes on retry
                        app.apiService.createMountEvent(req, idempotencyKey = event.localId).eventId
                    }
                    EVENT_TYPE_SD_TAG -> {
                        val req = json.decodeFromString<SdTagEventCreate>(event.payloadJson)
                        app.apiService.createSdTagEvent(req, idempotencyKey = event.localId).eventId
                    }
                    else -> {
                        dao.update(event.copy(lastError = "unknown event type ${event.eventType}"))
                        continue
                    }
                }
                dao.update(event.copy(syncedRemoteId = remoteId, lastError = null))
            } catch (e: Exception) {
                val msg = e.message ?: e::class.simpleName ?: "unknown"
                dao.update(event.copy(attempts = event.attempts + 1, lastError = msg))
                // Network / 5xx → retry the worker. 4xx → keep going through the rest.
                if (msg.contains("connect", ignoreCase = true) ||
                    msg.contains("timeout", ignoreCase = true) ||
                    msg.contains("HTTP 5", ignoreCase = true)
                ) {
                    transientFailure = true
                }
            }
        }

        // Garbage-collect synced rows older than 7 days
        dao.cleanupSynced(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000)

        return if (transientFailure) Result.retry() else Result.success()
    }

    companion object {
        const val EVENT_TYPE_MOUNT = "mount"
        const val EVENT_TYPE_SD_TAG = "sd_tag"
    }
}
