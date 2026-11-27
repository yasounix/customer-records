package com.example.customerrecords.model

enum class UserRole(val value: String, val label: String) {
  ADMIN("admin", "Admin"),
  STAFF("staff", "Staff"),
  PENDING("pending", "Pending Approval"),
  REVOKED("revoked", "Access Revoked");

  val isAuthorized: Boolean
    get() = this == ADMIN || this == STAFF

  companion object {
    fun fromValue(raw: String?): UserRole =
      entries.firstOrNull { it.value == raw?.trim()?.lowercase() } ?: PENDING
  }
}

data class UserProfile(
  val uid: String,
  val email: String,
  val displayName: String,
  val role: UserRole,
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
) {
  val isAuthorized: Boolean
    get() = role.isAuthorized
}

sealed interface AuthSessionState {
  data object FirebaseNotConfigured : AuthSessionState

  data object Loading : AuthSessionState

  data object Unauthenticated : AuthSessionState

  data class Unauthorized(
    val uid: String,
    val email: String,
    val displayName: String,
    val role: UserRole,
    val errorMessage: String? = null,
  ) : AuthSessionState

  data class Authorized(val profile: UserProfile) : AuthSessionState
}
