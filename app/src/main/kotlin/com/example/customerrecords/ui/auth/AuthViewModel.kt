package com.example.customerrecords.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.customerrecords.data.AuthRepository
import com.example.customerrecords.data.FirebaseAuthRepository
import com.example.customerrecords.model.CustomerValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
  val isSignUpMode: Boolean = false,
  val displayName: String = "",
  val email: String = "",
  val password: String = "",
  val confirmPassword: String = "",
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val infoMessage: String? = null,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(AuthUiState())
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

  fun setSignUpMode(signUp: Boolean) {
    _uiState.update {
      it.copy(
        isSignUpMode = signUp,
        errorMessage = null,
        infoMessage = null,
        confirmPassword = if (signUp) it.confirmPassword else "",
      )
    }
  }

  fun onDisplayNameChanged(value: String) {
    _uiState.update { it.copy(displayName = value, errorMessage = null) }
  }

  fun onEmailChanged(value: String) {
    _uiState.update { it.copy(email = value, errorMessage = null, infoMessage = null) }
  }

  fun onPasswordChanged(value: String) {
    _uiState.update { it.copy(password = value, errorMessage = null) }
  }

  fun onConfirmPasswordChanged(value: String) {
    _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
  }

  fun submit() {
    val state = _uiState.value
    if (state.isSubmitting) return

    val cleanEmail = state.email.trim()
    val cleanName = state.displayName.trim()

    val validationError =
      when {
        state.isSignUpMode && cleanName.isEmpty() -> "Full name is required."
        state.isSignUpMode && cleanName.length > FirebaseAuthRepository.MAX_DISPLAY_NAME_LENGTH ->
          "Full name must be ${FirebaseAuthRepository.MAX_DISPLAY_NAME_LENGTH} characters or fewer."
        cleanEmail.isEmpty() -> "Email address is required."
        !CustomerValidator.isValidEmailFormat(cleanEmail) -> "Enter a valid email address."
        state.password.isEmpty() -> "Password is required."
        state.isSignUpMode && state.password.length < MIN_PASSWORD_LENGTH ->
          "Password must be at least $MIN_PASSWORD_LENGTH characters."
        state.isSignUpMode && state.password != state.confirmPassword ->
          "Passwords do not match."
        else -> null
      }

    if (validationError != null) {
      _uiState.update { it.copy(errorMessage = validationError, infoMessage = null) }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
      val result =
        if (state.isSignUpMode) {
          authRepository.signUp(
            displayName = cleanName,
            email = cleanEmail,
            password = state.password,
          )
        } else {
          authRepository.signIn(email = cleanEmail, password = state.password)
        }
      result
        .onSuccess {
          _uiState.update { it.copy(isSubmitting = false, password = "", confirmPassword = "") }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              errorMessage = error.message ?: "Authentication failed.",
            )
          }
        }
    }
  }

  fun sendPasswordReset(targetEmail: String) {
    val cleanEmail = targetEmail.trim()
    if (cleanEmail.isEmpty() || !CustomerValidator.isValidEmailFormat(cleanEmail)) {
      _uiState.update { it.copy(errorMessage = "Enter a valid email address for password reset.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
      authRepository
        .sendPasswordReset(cleanEmail)
        .onSuccess {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              infoMessage = "Password reset instructions sent to $cleanEmail.",
            )
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isSubmitting = false,
              errorMessage = error.message ?: "Failed to send password reset email.",
            )
          }
        }
    }
  }

  companion object {
    const val MIN_PASSWORD_LENGTH = 6
  }
}
