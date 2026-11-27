package com.example.customerrecords.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.customerrecords.data.AuthRepository
import com.example.customerrecords.model.UserProfile
import com.example.customerrecords.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserManagementUiState(
  val isLoading: Boolean = true,
  val users: List<UserProfile> = emptyList(),
  val searchQuery: String = "",
  val errorMessage: String? = null,
  val roleUpdateMessage: String? = null,
  val updatingUids: Set<String> = emptySet(),
)

class UserManagementViewModel(private val authRepository: AuthRepository) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val updatingUids = MutableStateFlow<Set<String>>(emptySet())
  private val roleUpdateMessage = MutableStateFlow<String?>(null)

  val uiState: StateFlow<UserManagementUiState> =
    combine(
        authRepository.observeAllUsers().onStart { emit(Result.success(emptyList())) },
        searchQuery,
        updatingUids,
        roleUpdateMessage,
      ) { result, query, busy, message ->
        result.fold(
          onSuccess = { allUsers ->
            val cleanQuery = query.trim().lowercase()
            val filtered =
              if (cleanQuery.isEmpty()) allUsers
              else
                allUsers.filter { user ->
                  user.displayName.lowercase().contains(cleanQuery) ||
                    user.email.lowercase().contains(cleanQuery) ||
                    user.role.label.lowercase().contains(cleanQuery)
                }
            UserManagementUiState(
              isLoading = false,
              users = filtered,
              searchQuery = query,
              errorMessage = null,
              roleUpdateMessage = message,
              updatingUids = busy,
            )
          },
          onFailure = { error ->
            UserManagementUiState(
              isLoading = false,
              searchQuery = query,
              errorMessage = error.message ?: "Unable to load users.",
              roleUpdateMessage = message,
              updatingUids = busy,
            )
          },
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserManagementUiState(isLoading = true),
      )

  fun onSearchQueryChanged(query: String) {
    searchQuery.value = query
  }

  fun updateRole(uid: String, newRole: UserRole) {
    if (updatingUids.value.contains(uid)) return
    viewModelScope.launch {
      updatingUids.value = updatingUids.value + uid
      roleUpdateMessage.value = null
      authRepository.updateUserRole(uid, newRole)
        .onSuccess {
          roleUpdateMessage.value = "Role updated to ${newRole.label}."
        }
        .onFailure { error ->
          roleUpdateMessage.value = error.message ?: "Failed to update role."
        }
      updatingUids.value = updatingUids.value - uid
    }
  }

  fun clearRoleUpdateMessage() {
    roleUpdateMessage.value = null
  }
}
