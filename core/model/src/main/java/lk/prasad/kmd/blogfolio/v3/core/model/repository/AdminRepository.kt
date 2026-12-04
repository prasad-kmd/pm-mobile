package lk.prasad.kmd.blogfolio.v3.core.model.repository

import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession
import lk.prasad.kmd.blogfolio.v3.core.model.Client
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import lk.prasad.kmd.blogfolio.v3.core.model.ContentInsight
import lk.prasad.kmd.blogfolio.v3.core.model.Invoice

/**
 * Repository for admin features (auth, insights, invoices, moderation).
 */
interface AdminRepository {

    /**
     * Get current admin session (if authenticated).
     */
    suspend fun getSession(): AdminSession?

    /**
     * Login with username and password.
     * Returns challenge token for TOTP if required.
     */
    suspend fun login(username: String, password: String): Result<AdminSession>

    /**
     * Verify TOTP code.
     */
    suspend fun verifyTotp(challengeToken: String, code: String): Result<AdminSession>

    /**
     * Logout and clear session.
     */
    suspend fun logout()

    /**
     * Check if user is currently authenticated.
     */
    suspend fun isAuthenticated(): Boolean

    /**
     * Get content insights.
     */
    suspend fun getInsights(): Result<List<ContentInsight>>

    /**
     * Get invoices.
     */
    suspend fun getInvoices(): Result<List<Invoice>>

    /**
     * Create a new invoice.
     */
    suspend fun createInvoice(invoice: Invoice): Result<Invoice>

    /**
     * Update an existing invoice.
     */
    suspend fun updateInvoice(id: String, invoice: Invoice): Result<Invoice>

    /**
     * Delete an invoice.
     */
    suspend fun deleteInvoice(id: String): Result<Unit>

    /**
     * Get clients.
     */
    suspend fun getClients(): Result<List<Client>>

    /**
     * Create a new client.
     */
    suspend fun createClient(client: Client): Result<Client>

    /**
     * Get pending comments for moderation.
     */
    suspend fun getPendingComments(): Result<List<Comment>>

    /**
     * Moderate a comment (approve/reject).
     */
    suspend fun moderateComment(commentId: String, approved: Boolean): Result<Unit>

    /**
     * Purge content cache.
     */
    suspend fun purgeCache(): Result<Unit>
}
