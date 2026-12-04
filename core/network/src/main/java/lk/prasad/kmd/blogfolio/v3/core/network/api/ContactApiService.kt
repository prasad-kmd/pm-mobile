package lk.prasad.kmd.blogfolio.v3.core.network.api

import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormData
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormResponse
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * API service for the contact form.
 */
interface ContactApiService {

    @POST("api/contact/email")
    suspend fun submitContactForm(
        @Body form: ContactFormData
    ): ContactFormResponse
}
