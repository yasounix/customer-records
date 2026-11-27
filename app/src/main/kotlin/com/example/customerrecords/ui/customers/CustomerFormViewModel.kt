package com.example.customerrecords.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.customerrecords.data.CustomerRepository
import com.example.customerrecords.model.Customer
import com.example.customerrecords.model.CustomerDraft
import com.example.customerrecords.model.CustomerStatus
import com.example.customerrecords.model.CustomerValidator
import com.example.customerrecords.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomerFormUiState(
  val customerId: String? = null,
  val fullName: String = "",
  val email: String = "",
  val phone: String = "",
  val company: String = "",
  val address: String = "",
  val status: CustomerStatus = CustomerStatus.ACTIVE,
  val notes: String = "",
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val isLoading: Boolean = true,
  val saved: Boolean = false,
)

class CustomerFormViewModel(
  private val customerId: String?,
  private val customerRepository: CustomerRepository,
  private val currentUser: UserProfile,
) : ViewModel() {

  private val _uiState = MutableStateFlow(CustomerFormUiState(customerId = customerId, isLoading = true))
  val uiState: StateFlow<CustomerFormUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      if (customerId != null) {
        customerRepository.observeCustomer(customerId).collect { result ->
          result.fold(
            onSuccess = { customer ->
              if (customer != null) {
                _uiState.update { it.copy(
                  isLoading = false,
                  fullName = customer.fullName,
                  email = customer.email,
                  phone = customer.phone,
                  company = customer.company,
                  address = customer.address,
                  status = customer.status,
                  notes = customer.notes,
                )}
              }
            },
            onFailure = { error ->
              _uiState.update { it.copy(
                isLoading = false,
                errorMessage = error.message ?: "Failed to load customer record.",
              )}
            },
          )
        }
      } else {
        _uiState.update { it.copy(isLoading = false) }
      }
    }
  }

  fun onFullNameChanged(value: String) {
    _uiState.update { it.copy(fullName = value, errorMessage = null) }
  }

  fun onEmailChanged(value: String) {
    _uiState.update { it.copy(email = value, errorMessage = null) }
  }

  fun onPhoneChanged(value: String) {
    _uiState.update { it.copy(phone = value, errorMessage = null) }
  }

  fun onCompanyChanged(value: String) {
    _uiState.update { it.copy(company = value, errorMessage = null) }
  }

  fun onAddressChanged(value: String) {
    _uiState.update { it.copy(address = value, errorMessage = null) }
  }

  fun onNotesChanged(value: String) {
    _uiState.update { it.copy(notes = value, errorMessage = null) }
  }

  fun onStatusChanged(status: CustomerStatus) {
    _uiState.update { it.copy(status = status, errorMessage = null) }
  }

  fun saveCustomer() {
    val state = _uiState.value
    if (state.isSubmitting) return

    val draft = CustomerDraft(
      fullName = state.fullName,
      email = state.email,
      phone = state.phone,
      company = state.company,
      address = state.address,
      status = state.status,
      notes = state.notes,
    )

    val validation = CustomerValidator.validate(draft)
    if (!validation.isValid) {
      val message =
        validation.errors.fullNameError
          ?: validation.errors.emailError
          ?: validation.errors.phoneError
          ?: validation.errors.companyError
          ?: validation.errors.addressError
          ?: validation.errors.notesError
          ?: "Please fix invalid customer fields."
      _uiState.update { it.copy(errorMessage = message) }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val result = if (state.customerId == null) {
        customerRepository.createCustomer(validation.normalized, currentUser).map { Unit }
      } else {
        customerRepository.updateCustomer(state.customerId, validation.normalized, currentUser)
      }
      result.fold(
        onSuccess = {
          _uiState.update { it.copy(isSubmitting = false, saved = true) }
        },
        onFailure = { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              errorMessage = error.message ?: "Failed to save customer.",
            )
          }
        },
      )
    }
  }
}
