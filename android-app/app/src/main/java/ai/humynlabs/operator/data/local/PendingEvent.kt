package ai.humynlabs.operator.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Outbox row — every offline-capable event the app produces is first written here,
 * then drained by [ai.humynlabs.operator.data.sync.SyncWorker] when the device is online.
 *
 * `eventType` discriminates which API endpoint and which payload schema applies:
 *   "mount"  → POST /mount-events
 *   "sd_tag" → POST /sd-tag-events
 *
 * `payloadJson` is the request body as a JSON string (so we don't need a per-type table).
 */
@Entity(tableName = "pending_events")
data class PendingEvent(
    @PrimaryKey val localId: String,
    val eventType: String,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0,
    val lastError: String? = null,
    val syncedRemoteId: String? = null,
)
