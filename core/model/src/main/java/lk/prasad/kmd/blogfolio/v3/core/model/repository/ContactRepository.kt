package lk.prasad.kmd.blogfolio.v3.core.model.repository

import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormData
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormResponse

/**
 * Repository for contact form submissions.
 */
interface ContactRepository {

    /**
     * Submit a contact form.
     */
    suspend fun submitContactForm(form: ContactFormData): Result<ContactFormResponse>
}
