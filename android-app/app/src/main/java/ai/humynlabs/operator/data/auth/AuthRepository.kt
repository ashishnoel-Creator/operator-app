package ai.humynlabs.operator.data.auth

import ai.humynlabs.operator.data.api.ApiService
import ai.humynlabs.operator.data.api.UserDto
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokens: TokenStore,
) {
    val tokenFlow: Flow<String?> = tokens.tokenFlow
    val userIdFlow: Flow<String?> = tokens.userIdFlow

    /**
     * Calls the API; on success persists the token to DataStore so future requests
     * are auto-authenticated by [ai.humynlabs.operator.data.api.ApiClientFactory]'s
     * interceptor.
     */
    suspend fun login(usernameOrPhone: String, password: String): Result<Unit> = runCatching {
        val resp = api.login(usernameOrPhone, password)
        tokens.save(resp.accessToken, resp.userId, resp.role)
    }

    suspend fun me(): Result<UserDto> = runCatching { api.me() }

    suspend fun logout() = tokens.clear()
}
