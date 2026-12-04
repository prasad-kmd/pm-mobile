package lk.prasad.kmd.blogfolio.v3.usecase

import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContactRepository
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormData
import lk.prasad.kmd.blogfolio.v3.core.model.ContactFormResponse
import javax.inject.Inject

/**
 * Use case: Submit contact form.
 * Validates input before submission.
 */
class SubmitContactFormUseCase @Inject constructor(
    private val contactRepository: ContactRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        subject: String,
        message: String
    ): Result<ContactFormResponse> {
        // Basic validation
        if (name.isBlank()) return Result.Error(Exception("Name is required"))
        if (email.isBlank() || !email.contains("@")) {
            return Result.Error(Exception("Valid email is required"))
        }
        if (subject.isBlank()) return Result.Error(Exception("Subject is required"))
        if (message.isBlank()) return Result.Error(Exception("Message is required"))

        val form = ContactFormData(
            name = name.trim(),
            email = email.trim(),
            subject = subject.trim().take(120),
            message = message.trim()
        )

        return contactRepository.submitContactForm(form)
    }
}
