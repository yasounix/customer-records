package com.example.customerrecords.model

enum class CustomerStatus(val value: String, val label: String) {
  ACTIVE("ACTIVE", "Active"),
  LEAD("LEAD", "Lead"),
  INACTIVE("INACTIVE", "Inactive");

  companion object {
    fun fromValue(raw: String?): CustomerStatus =
      entries.firstOrNull { it.value == raw?.trim()?.uppercase() } ?: ACTIVE
  }
}

data class Customer(
  val id: String = "",
  val fullName: String = "",
  val email: String = "",
  val phone: String = "",
  val company: String = "",
  val address: String = "",
  val status: CustomerStatus = CustomerStatus.ACTIVE,
  val notes: String = "",
  val createdBy: String = "",
  val createdByEmail: String = "",
  val updatedBy: String = "",
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
)

data class CustomerDraft(
  val fullName: String = "",
  val email: String = "",
  val phone: String = "",
  val company: String = "",
  val address: String = "",
  val status: CustomerStatus = CustomerStatus.ACTIVE,
  val notes: String = "",
)

data class CustomerValidationErrors(
  val fullNameError: String? = null,
  val emailError: String? = null,
  val phoneError: String? = null,
  val companyError: String? = null,
  val addressError: String? = null,
  val notesError: String? = null,
) {
  val hasErrors: Boolean
    get() =
      fullNameError != null ||
        emailError != null ||
        phoneError != null ||
        companyError != null ||
        addressError != null ||
        notesError != null
}

data class CustomerValidationResult(
  val normalized: CustomerDraft,
  val errors: CustomerValidationErrors,
) {
  val isValid: Boolean
    get() = !errors.hasErrors
}

object CustomerValidator {
  const val MAX_FULL_NAME_LENGTH = 120
  const val MAX_EMAIL_LENGTH = 160
  const val MAX_PHONE_LENGTH = 40
  const val MAX_COMPANY_LENGTH = 120
  const val MAX_ADDRESS_LENGTH = 240
  const val MAX_NOTES_LENGTH = 2000

  private val emailRegex = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

  fun isValidEmailFormat(email: String): Boolean = emailRegex.matches(email)

  fun validate(draft: CustomerDraft): CustomerValidationResult {
    val normalized =
      CustomerDraft(
        fullName = draft.fullName.trim(),
        email = draft.email.trim(),
        phone = draft.phone.trim(),
        company = draft.company.trim(),
        address = draft.address.trim(),
        status = draft.status,
        notes = draft.notes.trim(),
      )

    val fullNameError =
      when {
        normalized.fullName.isEmpty() -> "Full name is required."
        normalized.fullName.length > MAX_FULL_NAME_LENGTH ->
          "Full name must be $MAX_FULL_NAME_LENGTH characters or fewer."
        else -> null
      }

    val emailError =
      when {
        normalized.email.length > MAX_EMAIL_LENGTH ->
          "Email must be $MAX_EMAIL_LENGTH characters or fewer."
        normalized.email.isNotEmpty() && !isValidEmailFormat(normalized.email) ->
          "Enter a valid email address."
        else -> null
      }

    val phoneError =
      if (normalized.phone.length > MAX_PHONE_LENGTH) {
        "Phone must be $MAX_PHONE_LENGTH characters or fewer."
      } else {
        null
      }

    val companyError =
      if (normalized.company.length > MAX_COMPANY_LENGTH) {
        "Company must be $MAX_COMPANY_LENGTH characters or fewer."
      } else {
        null
      }

    val addressError =
      if (normalized.address.length > MAX_ADDRESS_LENGTH) {
        "Address must be $MAX_ADDRESS_LENGTH characters or fewer."
      } else {
        null
      }

    val notesError =
      if (normalized.notes.length > MAX_NOTES_LENGTH) {
        "Notes must be $MAX_NOTES_LENGTH characters or fewer."
      } else {
        null
      }

    return CustomerValidationResult(
      normalized = normalized,
      errors =
        CustomerValidationErrors(
          fullNameError = fullNameError,
          emailError = emailError,
          phoneError = phoneError,
          companyError = companyError,
          addressError = addressError,
          notesError = notesError,
        ),
    )
  }
}
