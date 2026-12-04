package lk.prasad.kmd.blogfolio.v3.core.repository

import lk.prasad.kmd.blogfolio.v3.core.common.NetworkMonitor
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormData
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormResponse
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContactRepository
import lk.prasad.kmd.blogfolio.v3.core.network.api.ContactApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contact form repository — submits contact form data to the website's API.
 */
@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val contactApiService: ContactApiService,
    private val networkMonitor: NetworkMonitor
) : ContactRepository {

    override suspend fun submitContactForm(form: ContactFormData): Result<ContactFormResponse> {
        if (!networkMonitor.isOnline) {
            return Result.Error(Exception("No network connection"))
        }
        return try {
            val response = contactApiService.submitContactForm(form)
            Result.Success(response)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
