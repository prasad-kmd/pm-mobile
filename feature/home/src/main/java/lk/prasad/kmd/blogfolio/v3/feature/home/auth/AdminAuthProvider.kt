package lk.prasad.kmd.blogfolio.v3.feature.home.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.Flow
import lk.prasad.kmd.blogfolio.v3.core.auth.AdminSessionManager
import lk.prasad.kmd.blogfolio.v3.core.model.AdminSession

/**
 * Provides admin authentication state to any composable.
 * Wraps AdminSessionManager.sessionFlow for Compose consumption.
 */
@Composable
fun rememberAdminSession(
    viewModel: AdminAuthViewModel = hiltViewModel()
): AdminSession? {
    val uiState by viewModel.uiState.collectAsState()
    return when (val state = uiState) {
        is AdminAuthUiState.Success -> state.session
        else -> null
    }
}

/**
 * Auth-aware wrapper: shows content only if authenticated, else shows login.
 */
@Composable
fun AdminOnly(
    onNotAuthenticated: @Composable () -> Unit = { DefaultAdminGate() },
    content: @Composable (AdminSession) -> Unit
) {
    val viewModel: AdminAuthViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is AdminAuthUiState.Success -> content(state.session)
        else -> onNotAuthenticated()
    }
}

@Composable
private fun DefaultAdminGate() {
    // This is just a placeholder - actual gate is in the nav graph
}
