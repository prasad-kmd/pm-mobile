package lk.prasad.kmd.blogfolio.v3.core.repository

import lk.prasad.kmd.blogfolio.v3.core.auth.AdminSessionManager
import lk.prasad.kmd.blogfolio.v3.core.common.NetworkMonitor
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession
import lk.prasad.kmd.blogfolio.v3.core.model.Client
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import lk.prasad.kmd.blogfolio.v3.core.model.ContentInsight
import lk.prasad.kmd.blogfolio.v3.core.model.Invoice
import lk.prasad.kmd.blogfolio.v3.core.model.LoginRequest
import lk.prasad.kmd.blogfolio.v3.core.model.TotpVerifyRequest
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import lk.prasad.kmd.blogfolio.v3.core.network.api.AdminApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Admin repository — handles authentication, insights, invoices, and moderation.
 * All operations require a valid admin session cookie.
 */
@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val adminApiService: AdminApiService,
    private val sessionManager: AdminSessionManager,
    private val networkMonitor: NetworkMonitor
) : AdminRepository {

    override suspend fun getSession(): AdminSession? =
        sessionManager.getSession()

    override suspend fun login(username: String, password: String): Result<AdminSession> {
        return try {
            val response = adminApiService.login(LoginRequest(username, password))
            if (response.success && response.session != null) {
                sessionManager.saveSession(response.session)
                Result.Success(response.session)
            } else {
                Result.Error(Exception(response.error ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun verifyTotp(challengeToken: String, code: String): Result<AdminSession> {
        return try {
            val response = adminApiService.verifyTotp(TotpVerifyRequest(challengeToken, code))
            if (response.success && response.session != null) {
                sessionManager.saveSession(response.session)
                Result.Success(response.session)
            } else {
                Result.Error(Exception(response.error ?: "TOTP verification failed"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }

    override suspend fun isAuthenticated(): Boolean =
        sessionManager.isAuthenticated()

    override suspend fun getInsights(): Result<List<ContentInsight>> {
        return withAuth { cookie ->
            adminApiService.getInsights(cookie)
        }
    }

    override suspend fun getInvoices(): Result<List<Invoice>> {
        return withAuth { cookie ->
            adminApiService.getInvoices(cookie)
        }
    }

    override suspend fun createInvoice(invoice: Invoice): Result<Invoice> {
        return withAuth { cookie ->
            adminApiService.createInvoice(cookie, invoice)
        }
    }

    override suspend fun updateInvoice(id: String, invoice: Invoice): Result<Invoice> {
        return withAuth { cookie ->
            adminApiService.updateInvoice(cookie, id, invoice)
        }
    }

    override suspend fun deleteInvoice(id: String): Result<Unit> {
        return try {
            val session = sessionManager.getSession()
                ?: return Result.Error(Exception("Not authenticated"))
            val cookie = "admin_session=${session.token}"
            adminApiService.deleteInvoice(cookie, id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun getClients(): Result<List<Client>> {
        return withAuth { cookie ->
            adminApiService.getClients(cookie)
        }
    }

    override suspend fun createClient(client: Client): Result<Client> {
        return withAuth { cookie ->
            adminApiService.createClient(cookie, client)
        }
    }

    override suspend fun getPendingComments(): Result<List<Comment>> {
        return withAuth { cookie ->
            adminApiService.getPendingComments(cookie)
        }
    }

    override suspend fun moderateComment(commentId: String, approved: Boolean): Result<Unit> {
        return try {
            val session = sessionManager.getSession()
                ?: return Result.Error(Exception("Not authenticated"))
            val cookie = "admin_session=${session.token}"
            adminApiService.moderateComment(cookie, mapOf(
                "commentId" to commentId,
                "approved" to approved.toString()
            ))
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun purgeCache(): Result<Unit> {
        return try {
            val session = sessionManager.getSession()
                ?: return Result.Error(Exception("Not authenticated"))
            val cookie = "admin_session=${session.token}"
            adminApiService.purgeCache(cookie)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Helper: executes an API call with the admin session cookie.
     * Returns Error if not authenticated.
     */
    private suspend fun <T> withAuth(block: suspend (String) -> T): Result<T> {
        return try {
            val session = sessionManager.getSession()
                ?: return Result.Error(Exception("Not authenticated"))
            val cookie = "admin_session=${session.token}"
            Result.Success(block(cookie))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
