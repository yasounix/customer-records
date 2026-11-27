package com.example.customerrecords.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.customerrecords.data.CustomerRepository
import com.example.customerrecords.model.Customer
import com.example.customerrecords.model.CustomerStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

data class CustomerListUiState(
  val isLoading: Boolean = true,
  val customers: List<Customer> = emptyList(),
  val totalCount: Int = 0,
  val activeCount: Int = 0,
  val leadCount: Int = 0,
  val inactiveCount: Int = 0,
  val searchQuery: String = "",
  val selectedStatus: CustomerStatus? = null,
  val errorMessage: String? = null,
)

class CustomerListViewModel(customerRepository: CustomerRepository) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedStatus = MutableStateFlow<CustomerStatus?>(null)

  val uiState: StateFlow<CustomerListUiState> =
    combine(
        customerRepository.observeCustomers().onStart { emit(Result.success(emptyList())) },
        searchQuery,
        selectedStatus,
      ) { result, query, statusFilter ->
        result.fold(
          onSuccess = { allCustomers ->
            val cleanQuery = query.trim().lowercase()
            val filtered =
              allCustomers.filter { customer ->
                val matchesStatus = statusFilter == null || customer.status == statusFilter
                val matchesQuery =
                  cleanQuery.isEmpty() ||
                    customer.fullName.lowercase().contains(cleanQuery) ||
                    customer.company.lowercase().contains(cleanQuery) ||
                    customer.email.lowercase().contains(cleanQuery) ||
                    customer.phone.lowercase().contains(cleanQuery)
                matchesStatus && matchesQuery
              }
            CustomerListUiState(
              isLoading = false,
              customers = filtered,
              totalCount = allCustomers.size,
              activeCount = allCustomers.count { it.status == CustomerStatus.ACTIVE },
              leadCount = allCustomers.count { it.status == CustomerStatus.LEAD },
              inactiveCount = allCustomers.count { it.status == CustomerStatus.INACTIVE },
              searchQuery = query,
              selectedStatus = statusFilter,
              errorMessage = null,
            )
          },
          onFailure = { error ->
            CustomerListUiState(
              isLoading = false,
              searchQuery = query,
              selectedStatus = statusFilter,
              errorMessage = error.message ?: "Unable to load customer records.",
            )
          },
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CustomerListUiState(isLoading = true),
      )

  fun onSearchQueryChanged(query: String) {
    searchQuery.value = query
  }

  fun onStatusFilterSelected(status: CustomerStatus?) {
    selectedStatus.value = if (selectedStatus.value == status) null else status
  }
}
