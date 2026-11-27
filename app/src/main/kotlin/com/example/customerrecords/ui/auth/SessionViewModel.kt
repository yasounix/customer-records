package com.example.customerrecords.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.customerrecords.data.AuthRepository
import com.example.customerrecords.model.AuthSessionState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(private val authRepository: AuthRepository) : ViewModel() {

  val sessionState: StateFlow<AuthSessionState> =
    authRepository.sessionState.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = AuthSessionState.Loading,
    )

  fun refreshAccess() {
    viewModelScope.launch { authRepository.refreshProfile() }
  }

  fun signOut() {
    authRepository.signOut()
  }
}
