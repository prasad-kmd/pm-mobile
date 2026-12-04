package lk.prasad.kmd.blogfolio.v3.feature.home.admin.invoices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.common.Result
import lk.prasad.kmd.blogfolio.v3.core.model.Invoice
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import javax.inject.Inject

sealed interface InvoicesAdminUiState {
    data object Loading : InvoicesAdminUiState
    data class Error(val message: String) : InvoicesAdminUiState
    data class Success(
        val invoices: List<Invoice>,
        val totalAmount: String
    ) : InvoicesAdminUiState
}

@HiltViewModel
class InvoicesAdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InvoicesAdminUiState>(InvoicesAdminUiState.Loading)
    val uiState: StateFlow<InvoicesAdminUiState> = _uiState.asStateFlow()

    init {
        loadInvoices()
    }

    fun refresh() = loadInvoices()

    private fun loadInvoices() {
        viewModelScope.launch {
            _uiState.value = InvoicesAdminUiState.Loading
            when (val result = adminRepository.getInvoices()) {
                is Result.Success -> {
                    val total = result.data.sumOf { it.amount }
                    val currency = result.data.firstOrNull()?.currency ?: "USD"
                    _uiState.value = InvoicesAdminUiState.Success(
                        invoices = result.data,
                        totalAmount = "$currency ${String.format("%.2f", total)}"
                    )
                }
                is Result.Error -> _uiState.value = InvoicesAdminUiState.Error(
                    result.message ?: "Failed to load invoices"
                )
                is Result.Loading -> { /* ignore */ }
            }
        }
    }
}
