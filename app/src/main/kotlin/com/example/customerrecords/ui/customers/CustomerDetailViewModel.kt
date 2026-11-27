package com.example.customerrecords.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.customerrecords.data.CustomerRepository
import com.example.customerrecords.model.Customer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CustomerDetailUiState {
  data object Loading : CustomerDetailUiState

  data object NotFound : CustomerDetailUiState

  data class Error(val message: String) : CustomerDetailUiState

  data class Ready(
    val customer: Customer,
    val isDeleting: Boolean = false,
    val actionError: String? = null,
  ) : CustomerDetailUiState
}

class CustomerDetailViewModel(
  private val customerId: String,
  private val customerRepository: CustomerRepository,
) : ViewModel() {

  private val isDeleting = MutableStateFlow(false)
  private val actionError = MutableStateFlow<String?>(null)

  val uiState: StateFlow<CustomerDetailUiState> =
    combine(
        customerRepository.observeCustomer(customerId),
        isDeleting,
        actionError,
      ) { result, deleting, err ->
        result.fold(
          onSuccess = { customer ->
            if (customer == null) {
              CustomerDetailUiState.NotFound
            } else {
              CustomerDetailUiState.Ready(
                customer = customer,
                isDeleting = deleting,
                actionError = err,
              )
            }
          },
          onFailure = { error ->
            CustomerDetailUiState.Error(error.message ?: "Unable to load customer record.")
          },
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CustomerDetailUiState.Loading,
      )

  fun deleteCustomer(onDeleted: () -> Unit) {
    if (isDeleting.value) return
    viewModelScope.launch {
      isDeleting.value = true
      actionError.value = null
      customerRepository
        .deleteCustomer(customerId)
        .onSuccess {
          isDeleting.value = false
          onDeleted()
        }
        .onFailure { error ->
          isDeleting.value = false
          actionError.value = error.message ?: "Failed to delete customer."
        }
    }
  }
}
