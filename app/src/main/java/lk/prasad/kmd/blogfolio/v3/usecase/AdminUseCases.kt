package lk.prasad.kmd.blogfolio.v3.usecase

import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

/**
 * Use case: Admin login flow.
 * Returns session on success, or challenge token if TOTP is required.
 */
class AdminLoginUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<AdminSession> =
        adminRepository.login(username, password)
}

/**
 * Use case: Verify TOTP code during 2FA.
 */
class VerifyTotpUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke(challengeToken: String, code: String): Result<AdminSession> =
        adminRepository.verifyTotp(challengeToken, code)
}

/**
 * Use case: Admin logout.
 */
class AdminLogoutUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke() = adminRepository.logout()
}

/**
 * Use case: Check if user is authenticated.
 */
class CheckAuthUseCase @Inject constructor(
    private val adminRepository: AdminRepository
) {
    suspend operator fun invoke(): Boolean = adminRepository.isAuthenticated()
}
