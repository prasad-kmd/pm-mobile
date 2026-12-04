package lk.prasad.kmd.blogfolio.v3.core.network.api

import lk.prasad.kmd.blogfolio.v3.core.model.LoginRequest
import lk.prasad.kmd.blogfolio.v3.core.model.LoginResponse
import lk.prasad.kmd.blogfolio.v3.core.model.TotpVerifyRequest
import lk.prasad.kmd.blogfolio.v3.core.model.ContentInsight
import lk.prasad.kmd.blogfolio.v3.core.model.Invoice
import lk.prasad.kmd.blogfolio.v3.core.model.Client
import lk.prasad.kmd.blogfolio.v3.core.model.Comment
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Header

/**
 * API service for admin features (auth, insights, invoices, moderation).
 */
interface AdminApiService {

    // ─── Authentication ───────────────────────────────────────
    @POST("api/admin/session")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("api/admin/session/totp")
    suspend fun verifyTotp(
        @Body request: TotpVerifyRequest
    ): LoginResponse

    @DELETE("api/admin/session")
    suspend fun logout(
        @Header("Cookie") cookie: String
    )

    // ─── Content Insights ─────────────────────────────────────
    @GET("api/admin/insights")
    suspend fun getInsights(
        @Header("Cookie") cookie: String
    ): List<ContentInsight>

    // ─── Invoices ─────────────────────────────────────────────
    @GET("api/admin/invoices")
    suspend fun getInvoices(
        @Header("Cookie") cookie: String
    ): List<Invoice>

    @POST("api/admin/invoices")
    suspend fun createInvoice(
        @Header("Cookie") cookie: String,
        @Body invoice: Invoice
    ): Invoice

    @PUT("api/admin/invoices/{id}")
    suspend fun updateInvoice(
        @Header("Cookie") cookie: String,
        @Path("id") id: String,
        @Body invoice: Invoice
    ): Invoice

    @DELETE("api/admin/invoices/{id}")
    suspend fun deleteInvoice(
        @Header("Cookie") cookie: String,
        @Path("id") id: String
    )

    // ─── Clients ──────────────────────────────────────────────
    @GET("api/admin/clients")
    suspend fun getClients(
        @Header("Cookie") cookie: String
    ): List<Client>

    @POST("api/admin/clients")
    suspend fun createClient(
        @Header("Cookie") cookie: String,
        @Body client: Client
    ): Client

    // ─── Comments Moderation ──────────────────────────────────
    @GET("api/admin/comments")
    suspend fun getPendingComments(
        @Header("Cookie") cookie: String
    ): List<Comment>

    @POST("api/admin/comments/moderate")
    suspend fun moderateComment(
        @Header("Cookie") cookie: String,
        @Body moderation: Map<String, String>
    )

    // ─── Cache ────────────────────────────────────────────────
    @POST("api/admin/cache/purge")
    suspend fun purgeCache(
        @Header("Cookie") cookie: String
    )
}
