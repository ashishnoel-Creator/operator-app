package ai.humynlabs.operator.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingEventDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: PendingEvent)

    @Update
    suspend fun update(event: PendingEvent)

    @Query("SELECT * FROM pending_events WHERE syncedRemoteId IS NULL ORDER BY createdAt ASC")
    suspend fun getUnsynced(): List<PendingEvent>

    @Query("SELECT COUNT(*) FROM pending_events WHERE syncedRemoteId IS NULL")
    fun unsyncedCountFlow(): Flow<Int>

    @Query("DELETE FROM pending_events WHERE syncedRemoteId IS NOT NULL AND createdAt < :olderThan")
    suspend fun cleanupSynced(olderThan: Long)
}
