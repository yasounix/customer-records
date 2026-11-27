package com.example.customerrecords.data

import android.content.Context
import com.example.customerrecords.model.Customer
import com.example.customerrecords.model.CustomerDraft
import com.example.customerrecords.model.CustomerStatus
import com.example.customerrecords.model.CustomerValidator
import com.example.customerrecords.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface CustomerRepository {
  fun observeCustomers(): Flow<Result<List<Customer>>>

  fun observeCustomer(customerId: String): Flow<Result<Customer?>>

  suspend fun createCustomer(draft: CustomerDraft, currentUser: UserProfile): Result<String>

  suspend fun updateCustomer(
    customerId: String,
    draft: CustomerDraft,
    currentUser: UserProfile,
  ): Result<Unit>

  suspend fun deleteCustomer(customerId: String): Result<Unit>
}

class FirestoreCustomerRepository(private val appContext: Context) : CustomerRepository {

  private val firestore: FirebaseFirestore
    get() = Firebase.firestore

  override fun observeCustomers(): Flow<Result<List<Customer>>> = callbackFlow {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
      close()
      return@callbackFlow
    }

    val registration =
      firestore
        .collection(CUSTOMERS_COLLECTION)
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            trySend(Result.failure(Exception(mapError(error.message))))
            return@addSnapshotListener
          }
          val customers = snapshot?.documents?.mapNotNull { it.toCustomerOrNull() }.orEmpty()
          trySend(Result.success(customers))
        }

    awaitClose { registration.remove() }
  }

  override fun observeCustomer(customerId: String): Flow<Result<Customer?>> = callbackFlow {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
      close()
      return@callbackFlow
    }

    val registration =
      firestore
        .collection(CUSTOMERS_COLLECTION)
        .document(customerId)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            trySend(Result.failure(Exception(mapError(error.message))))
            return@addSnapshotListener
          }
          val customer = if (snapshot != null && snapshot.exists()) snapshot.toCustomerOrNull() else null
          trySend(Result.success(customer))
        }

    awaitClose { registration.remove() }
  }

  override suspend fun createCustomer(
    draft: CustomerDraft,
    currentUser: UserProfile,
  ): Result<String> {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      return Result.failure(IllegalStateException("Firebase is not configured."))
    }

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
      return Result.failure(IllegalArgumentException(message))
    }

    val clean = validation.normalized
    return try {
      val docRef = firestore.collection(CUSTOMERS_COLLECTION).document()
      val payload =
        hashMapOf(
          "fullName" to clean.fullName,
          "email" to clean.email,
          "phone" to clean.phone,
          "company" to clean.company,
          "address" to clean.address,
          "status" to clean.status.value,
          "notes" to clean.notes,
          "createdBy" to currentUser.uid,
          "createdByEmail" to currentUser.email,
          "updatedBy" to currentUser.uid,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: Exception) {
      Result.failure(Exception(mapError(e.localizedMessage), e))
    }
  }

  override suspend fun updateCustomer(
    customerId: String,
    draft: CustomerDraft,
    currentUser: UserProfile,
  ): Result<Unit> {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      return Result.failure(IllegalStateException("Firebase is not configured."))
    }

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
      return Result.failure(IllegalArgumentException(message))
    }

    val clean = validation.normalized
    return try {
      val updates =
        mapOf(
          "fullName" to clean.fullName,
          "email" to clean.email,
          "phone" to clean.phone,
          "company" to clean.company,
          "address" to clean.address,
          "status" to clean.status.value,
          "notes" to clean.notes,
          "updatedBy" to currentUser.uid,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      firestore.collection(CUSTOMERS_COLLECTION).document(customerId).update(updates).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(Exception(mapError(e.localizedMessage), e))
    }
  }

  override suspend fun deleteCustomer(customerId: String): Result<Unit> {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      return Result.failure(IllegalStateException("Firebase is not configured."))
    }
    return try {
      firestore.collection(CUSTOMERS_COLLECTION).document(customerId).delete().await()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(Exception(mapError(e.localizedMessage), e))
    }
  }

  private fun DocumentSnapshot.toCustomerOrNull(): Customer? {
    val fullName = getString("fullName") ?: return null
    val createdAt = (get("createdAt") as? Timestamp)?.toDate()?.time ?: 0L
    val updatedAt = (get("updatedAt") as? Timestamp)?.toDate()?.time ?: 0L
    return Customer(
      id = id,
      fullName = fullName,
      email = getString("email").orEmpty(),
      phone = getString("phone").orEmpty(),
      company = getString("company").orEmpty(),
      address = getString("address").orEmpty(),
      status = CustomerStatus.fromValue(getString("status")),
      notes = getString("notes").orEmpty(),
      createdBy = getString("createdBy").orEmpty(),
      createdByEmail = getString("createdByEmail").orEmpty(),
      updatedBy = getString("updatedBy").orEmpty(),
      createdAtMillis = createdAt,
      updatedAtMillis = updatedAt,
    )
  }

  private fun mapError(raw: String?): String =
    if (raw?.contains("PERMISSION_DENIED", ignoreCase = true) == true) {
      "Access denied. Your account must be authorized to manage customer records."
    } else {
      raw ?: "Unable to sync customer records."
    }

  companion object {
    const val CUSTOMERS_COLLECTION = "customers"
  }
}
