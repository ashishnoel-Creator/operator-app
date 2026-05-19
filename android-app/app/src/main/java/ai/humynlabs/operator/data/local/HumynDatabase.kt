package ai.humynlabs.operator.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PendingEvent::class],
    version = 1,
    exportSchema = false,
)
abstract class HumynDatabase : RoomDatabase() {
    abstract fun pendingEventDao(): PendingEventDao

    companion object {
        fun build(context: Context): HumynDatabase = Room.databaseBuilder(
            context.applicationContext,
            HumynDatabase::class.java,
            "humyn_operator.db",
        ).build()
    }
}
