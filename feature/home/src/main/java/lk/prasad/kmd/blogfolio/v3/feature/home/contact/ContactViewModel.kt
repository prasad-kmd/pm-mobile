package lk.prasad.kmd.blogfolio.v3.feature.home.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContactRepository
import javax.inject.Inject

sealed interface ContactUiState {
    data object Idle : ContactUiState
    data object Submitting : ContactUiState
    data object Success : ContactUiState
    data class Error(val message: String) : ContactUiState
}

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<ContactUiState>(ContactUiState.Idle)
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()
    
    fun submitForm(name: String, email: String, subject: String, message: String) {
        viewModelScope.launch {
            _uiState.value = ContactUiState.Submitting
            
            val formData = lk.prasad.kmd.blogfolio.v3.core.model.ContactFormData(
                name = name,
                email = email,
                subject = subject,
                message = message
            )
            
            val result = contactRepository.submitContactForm(formData)
            
            result.fold(
                onSuccess = {
                    _uiState.value = ContactUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = ContactUiState.Error(
                        error.message ?: "Failed to send message"
                    )
                }
            )
        }
    }
    
    fun resetForm() {
        _uiState.value = ContactUiState.Idle
    }
}
