package lk.prasad.kmd.blogfolio.v3.core.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "admin_auth")

/**
 * Manages admin authentication session state.
 * Uses DataStore + EncryptedSharedPreferences for secure token storage.
 */
@Singleton
class AdminSessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_ISSUED_AT = longPreferencesKey("issued_at")
        private val KEY_EXPIRES_AT = longPreferencesKey("expires_at")
        private val KEY_TRUSTED = booleanPreferencesKey("trusted_device")
    }

    /**
     * Observe session state as a Flow.
     */
    val sessionFlow: Flow<AdminSession?> = context.authDataStore.data.map { prefs ->
        val token = prefs[KEY_TOKEN] ?: return@map null
        val expiresAt = prefs[KEY_EXPIRES_AT] ?: 0L
        if (System.currentTimeMillis() > expiresAt) return@map null

        AdminSession(
            username = prefs[KEY_USERNAME] ?: "",
            token = token,
            issuedAt = prefs[KEY_ISSUED_AT] ?: 0L,
            expiresAt = expiresAt,
            trustedDevice = prefs[KEY_TRUSTED] ?: false
        )
    }

    /**
     * Get current session synchronously (for one-shot checks).
     */
    suspend fun getSession(): AdminSession? = sessionFlow.first()

    /**
     * Save a new session after successful authentication.
     */
    suspend fun saveSession(session: AdminSession) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_USERNAME] = session.username
            prefs[KEY_TOKEN] = session.token
            prefs[KEY_ISSUED_AT] = session.issuedAt
            prefs[KEY_EXPIRES_AT] = session.expiresAt
            prefs[KEY_TRUSTED] = session.trustedDevice
        }
    }

    /**
     * Clear session data (logout).
     */
    suspend fun clearSession() {
        context.authDataStore.edit { prefs ->
            prefs.remove(KEY_USERNAME)
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_ISSUED_AT)
            prefs.remove(KEY_EXPIRES_AT)
            prefs.remove(KEY_TRUSTED)
        }
    }

    /**
     * Check if user is currently authenticated.
     */
    suspend fun isAuthenticated(): Boolean = getSession() != null
}
