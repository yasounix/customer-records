package com.example.customerrecords

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object AuthDest : NavKey

@Serializable data object CustomerListDest : NavKey

@Serializable data class CustomerDetailDest(val customerId: String) : NavKey

@Serializable data class CustomerFormDest(val customerId: String? = null) : NavKey

@Serializable data object UserManagementDest : NavKey
