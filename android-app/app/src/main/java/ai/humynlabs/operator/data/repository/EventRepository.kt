package ai.humynlabs.operator.data.repository

import android.content.Context
import ai.humynlabs.operator.data.api.MountEventCreate
import ai.humynlabs.operator.data.api.SdTagEventCreate
import ai.humynlabs.operator.data.local.PendingEvent
import ai.humynlabs.operator.data.local.PendingEventDao
import ai.humynlabs.operator.data.sync.SyncScheduler
import ai.humynlabs.operator.data.sync.SyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

/**
 * Outbox-pattern repository for the two event types. The app NEVER calls the
 * API directly for these — it always goes through here so the offline guarantee
 * holds even on flaky factory networks.
 */
class EventRepository(
    private val dao: PendingEventDao,
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun queueMountEvent(req: MountEventCreate): String {
        val localId = UUID.randomUUID().toString()
        dao.insert(
            PendingEvent(
                localId = localId,
                eventType = SyncWorker.EVENT_TYPE_MOUNT,
                payloadJson = json.encodeToString(req),
            )
        )
        SyncScheduler.scheduleImmediate(context)
        return localId
    }

    suspend fun queueSdTagEvent(req: SdTagEventCreate): String {
        val localId = UUID.randomUUID().toString()
        dao.insert(
            PendingEvent(
                localId = localId,
                eventType = SyncWorker.EVENT_TYPE_SD_TAG,
                payloadJson = json.encodeToString(req),
            )
        )
        SyncScheduler.scheduleImmediate(context)
        return localId
    }

    val pendingCountFlow: Flow<Int> = dao.unsyncedCountFlow()
}
