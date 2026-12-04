package lk.prasad.kmd.blogfolio.v3.core.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Global observable authentication state holder.
 * This is a singleton that holds the current session state
 * and can be observed from any composable in the app.
 */
@Singleton
class AdminAuthStateHolder @Inject constructor(
    private val sessionManager: AdminSessionManager
) {
    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Unknown)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    sealed interface SessionState {
        data object Unknown : SessionState
        data object Unauthenticated : SessionState
        data class Authenticated(val session: AdminSession) : SessionState
    }

    /**
     * Initialize the holder by loading any existing session.
     * Should be called from the Application or main Activity.
     */
    suspend fun initialize() {
        val session = sessionManager.getSession()
        _sessionState.value = if (session != null) {
            SessionState.Authenticated(session)
        } else {
            SessionState.Unauthenticated
        }
    }

    /**
     * Update the state after a successful login.
     */
    fun onLoginSuccess(session: AdminSession) {
        _sessionState.value = SessionState.Authenticated(session)
    }

    /**
     * Update the state after logout.
     */
    fun onLogout() {
        _sessionState.value = SessionState.Unauthenticated
    }

    /**
     * Check if currently authenticated.
     */
    fun isAuthenticated(): Boolean = _sessionState.value is SessionState.Authenticated

    /**
     * Get current session or null.
     */
    fun currentSession(): AdminSession? = (_sessionState.value as? SessionState.Authenticated)?.session

    /**
     * Observable flow of session state.
     */
    val sessionFlow: Flow<SessionState> = _sessionState
}
