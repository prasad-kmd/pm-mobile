package lk.prasad.kmd.blogfolio.v3.core.model

import kotlinx.serialization.Serializable

/**
 * Admin session data after successful authentication.
 */
@Serializable
data class AdminSession(
    val username: String = "",
    val token: String = "",
    val issuedAt: Long = 0L,
    val expiresAt: Long = 0L,
    val trustedDevice: Boolean = false
)

/**
 * Login request payload.
 */
@Serializable
data class LoginRequest(
    val username: String = "",
    val password: String = ""
)

/**
 * Login response from the admin API.
 */
@Serializable
data class LoginResponse(
    val success: Boolean = false,
    val challengeToken: String? = null,
    val session: AdminSession? = null,
    val error: String? = null
)

/**
 * TOTP verification request.
 */
@Serializable
data class TotpVerifyRequest(
    val challengeToken: String = "",
    val code: String = ""
)
