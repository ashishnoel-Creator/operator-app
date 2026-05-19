package ai.humynlabs.operator

import android.app.Application
import ai.humynlabs.operator.data.api.ApiClientFactory
import ai.humynlabs.operator.data.auth.AuthRepository
import ai.humynlabs.operator.data.auth.TokenStore
import ai.humynlabs.operator.data.local.HumynDatabase
import ai.humynlabs.operator.data.repository.EventRepository
import ai.humynlabs.operator.data.sync.SyncScheduler

/**
 * Application-wide singletons. Manual DI for V1 — no Hilt yet to keep build simple.
 * Access via `(LocalContext.current.applicationContext as HumynApp).<thing>`.
 */
class HumynApp : Application() {
    val tokenStore: TokenStore by lazy { TokenStore(applicationContext) }
    val apiService by lazy { ApiClientFactory.create(BuildConfig.API_BASE_URL, tokenStore) }
    val authRepository by lazy { AuthRepository(apiService, tokenStore) }

    val database: HumynDatabase by lazy { HumynDatabase.build(applicationContext) }
    val eventRepository: EventRepository by lazy {
        EventRepository(database.pendingEventDao(), applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        // Periodic safety-net sync — every 15 min, whenever network's up
        SyncScheduler.schedulePeriodic(applicationContext)
    }
}
