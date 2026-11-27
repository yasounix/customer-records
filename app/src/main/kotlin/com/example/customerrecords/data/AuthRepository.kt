package com.example.customerrecords.data

import android.content.Context
import com.example.customerrecords.model.AuthSessionState
import com.example.customerrecords.model.UserProfile
import com.example.customerrecords.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

interface AuthRepository {
  val sessionState: Flow<AuthSessionState>

  suspend fun signIn(email: String, password: String): Result<Unit>

  suspend fun signUp(displayName: String, email: String, password: String): Result<Unit>

  suspend fun sendPasswordReset(email: String): Result<Unit>

  suspend fun refreshProfile(): Result<Unit>

  fun signOut()

  fun observeAllUsers(): Flow<Result<List<UserProfile>>>

  suspend fun updateUserRole(uid: String, newRole: UserRole): Result<Unit>
}

class FirebaseAuthRepository(private val appContext: Context) : AuthRepository {

  private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

  private val auth: FirebaseAuth
    get() = Firebase.auth

  private val firestore: FirebaseFirestore
    get() = Firebase.firestore

  @OptIn(ExperimentalCoroutinesApi::class)
  override val sessionState: Flow<AuthSessionState> =
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      flowOf(AuthSessionState.FirebaseNotConfigured)
    } else {
      authUserFlow()
        .combine(refreshTrigger) { user, _ -> user }
        .flatMapLatest { user ->
          if (user == null) {
            flowOf(AuthSessionState.Unauthenticated)
          } else {
            observeUserProfile(user)
          }
        }
    }

  private fun authUserFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth -> trySend(firebaseAuth.currentUser) }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
  }

  private fun observeUserProfile(firebaseUser: FirebaseUser): Flow<AuthSessionState> = callbackFlow {
    trySend(AuthSessionState.Loading)
    val docRef = firestore.collection(USERS_COLLECTION).document(firebaseUser.uid)
    var ensureLaunched = false

    val registration =
      docRef.addSnapshotListener { snapshot, error ->
        if (error != null) {
          trySend(
            AuthSessionState.Unauthorized(
              uid = firebaseUser.uid,
              email = firebaseUser.email.orEmpty(),
              displayName = firebaseUser.displayName.orEmpty(),
              role = UserRole.PENDING,
              errorMessage = error.localizedMessage ?: "Unable to verify user authorization.",
            )
          )
          return@addSnapshotListener
        }

        if (snapshot == null || !snapshot.exists()) {
          if (!ensureLaunched) {
            ensureLaunched = true
            launch {
              runCatching { ensurePendingProfile(firebaseUser) }
                .onFailure { err ->
                  trySend(
                    AuthSessionState.Unauthorized(
                      uid = firebaseUser.uid,
                      email = firebaseUser.email.orEmpty(),
                      displayName = firebaseUser.displayName.orEmpty(),
                      role = UserRole.PENDING,
                      errorMessage = err.localizedMessage,
                    )
                  )
                }
            }
          }
          return@addSnapshotListener
        }

        val profile = snapshot.toUserProfile(firebaseUser)
        if (profile.isAuthorized) {
          trySend(AuthSessionState.Authorized(profile))
        } else {
          trySend(
            AuthSessionState.Unauthorized(
              uid = profile.uid,
              email = profile.email,
              displayName = profile.displayName,
              role = profile.role,
            )
          )
        }
      }

    awaitClose { registration.remove() }
  }

  private suspend fun ensurePendingProfile(firebaseUser: FirebaseUser, explicitName: String? = null) {
    val docRef = firestore.collection(USERS_COLLECTION).document(firebaseUser.uid)
    val existing = docRef.get().await()
    if (existing.exists()) return

    val resolvedName =
      explicitName?.trim()?.takeIf { it.isNotEmpty() }
        ?: firebaseUser.displayName?.trim()?.takeIf { it.isNotEmpty() }
        ?: firebaseUser.email?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: "User"

    val payload =
      hashMapOf(
        "uid" to firebaseUser.uid,
        "email" to (firebaseUser.email ?: ""),
        "displayName" to resolvedName.take(MAX_DISPLAY_NAME_LENGTH),
        "role" to UserRole.PENDING.value,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    docRef.set(payload).await()
  }

  override suspend fun signIn(email: String, password: String): Result<Unit> =
    runCatchingAuth {
      auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

  override suspend fun signUp(displayName: String, email: String, password: String): Result<Unit> =
    runCatchingAuth {
      val cleanName = displayName.trim().take(MAX_DISPLAY_NAME_LENGTH)
      val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
      val user = result.user ?: error("Account was created, but user session is unavailable.")
      if (cleanName.isNotEmpty()) {
        val profileUpdates = UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
        user.updateProfile(profileUpdates).await()
      }
      ensurePendingProfile(user, explicitName = cleanName)
    }

  override suspend fun sendPasswordReset(email: String): Result<Unit> =
    runCatchingAuth {
      auth.sendPasswordResetEmail(email.trim()).await()
    }

  override suspend fun refreshProfile(): Result<Unit> = runCatching {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) return@runCatching
    auth.currentUser?.reload()?.await()
    refreshTrigger.emit(Unit)
  }

  override fun signOut() {
    if (FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      auth.signOut()
    }
  }

  override fun observeAllUsers(): Flow<Result<List<UserProfile>>> = callbackFlow {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      trySend(Result.failure(IllegalStateException("Firebase is not configured.")))
      close()
      return@callbackFlow
    }

    val registration =
      firestore
        .collection(USERS_COLLECTION)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            trySend(Result.failure(Exception(mapFirestoreError(error.message))))
            return@addSnapshotListener
          }
          val users = snapshot?.documents?.mapNotNull { it.toUserProfileOrNull() }.orEmpty()
          trySend(Result.success(users))
        }

    awaitClose { registration.remove() }
  }

  override suspend fun updateUserRole(uid: String, newRole: UserRole): Result<Unit> = runCatching {
    firestore
      .collection(USERS_COLLECTION)
      .document(uid)
      .update(
        mapOf(
          "role" to newRole.value,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      )
      .await()
  }

  private suspend inline fun runCatchingAuth(crossinline block: suspend () -> Unit): Result<Unit> {
    if (!FirebaseSessionProvider.isFirebaseConfigured(appContext)) {
      return Result.failure(IllegalStateException("Firebase is not configured. Add app/google-services.json first."))
    }
    return try {
      block()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(IllegalStateException(mapAuthException(e), e))
    }
  }

  private fun DocumentSnapshot.toUserProfile(fallbackUser: FirebaseUser): UserProfile {
    val createdAt = (get("createdAt") as? Timestamp)?.toDate()?.time ?: 0L
    val updatedAt = (get("updatedAt") as? Timestamp)?.toDate()?.time ?: 0L
    return UserProfile(
      uid = getString("uid") ?: id,
      email = getString("email") ?: fallbackUser.email.orEmpty(),
      displayName = getString("displayName") ?: fallbackUser.displayName.orEmpty(),
      role = UserRole.fromValue(getString("role")),
      createdAtMillis = createdAt,
      updatedAtMillis = updatedAt,
    )
  }

  private fun DocumentSnapshot.toUserProfileOrNull(): UserProfile? {
    val uidValue = getString("uid") ?: id
    val emailValue = getString("email") ?: return null
    val createdAt = (get("createdAt") as? Timestamp)?.toDate()?.time ?: 0L
    val updatedAt = (get("updatedAt") as? Timestamp)?.toDate()?.time ?: 0L
    return UserProfile(
      uid = uidValue,
      email = emailValue,
      displayName = getString("displayName").orEmpty(),
      role = UserRole.fromValue(getString("role")),
      createdAtMillis = createdAt,
      updatedAtMillis = updatedAt,
    )
  }

  private fun mapAuthException(error: Exception): String =
    when (error) {
      is FirebaseAuthInvalidUserException -> "No account found with that email address."
      is FirebaseAuthInvalidCredentialsException -> "Invalid email or password. Please check and try again."
      is FirebaseAuthUserCollisionException -> "An account with this email address already exists."
      is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
      is FirebaseNetworkException -> "Network error. Check your internet connection and try again."
      else -> error.localizedMessage ?: "Authentication failed. Please try again."
    }

  private fun mapFirestoreError(raw: String?): String =
    if (raw?.contains("PERMISSION_DENIED", ignoreCase = true) == true) {
      "Permission denied. Admin privileges are required to view or manage users."
    } else {
      raw ?: "Unable to load users."
    }

  companion object {
    const val USERS_COLLECTION = "users"
    const val MAX_DISPLAY_NAME_LENGTH = 80
  }
}
