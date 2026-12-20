package com.sabrina.habittrackerproduction.data

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.sabrina.habittrackerproduction.domain.model.AuthUser
import com.sabrina.habittrackerproduction.domain.model.AuthenticationException
import com.sabrina.habittrackerproduction.domain.model.AuthenticationFailure
import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseAuthenticationRepository(
    private val firebaseAuth: FirebaseAuth
) : AuthenticationRepository {
    override val authState: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.let { user ->
                AuthUser(user.uid, user.email, user.displayName, user.isEmailVerified)
            })
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthUser {
        firebaseAuth.signInWithEmailAndPassword(email, password).await()
        firebaseAuth.currentUser?.reload()?.await()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override suspend fun createAccount(email: String, password: String): AuthUser {
        firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        firebaseAuth.currentUser?.sendEmailVerification()?.await()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override suspend fun resendEmailVerification() {
        val user = firebaseAuth.currentUser ?: error("There is no signed-in account to verify.")
        user.sendEmailVerification().await()
    }

    override suspend fun refreshCurrentUser(): AuthUser? {
        val user = firebaseAuth.currentUser ?: return null
        user.reload().await()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override suspend fun sendPasswordReset(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AuthUser {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential).await()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override fun signOut() = firebaseAuth.signOut()

    private fun com.google.firebase.auth.FirebaseUser?.toAuthUser(): AuthUser =
        this?.let { AuthUser(uid, email, displayName, isEmailVerified) }
            ?: error("Firebase completed authentication without an active user.")
}

private suspend fun Task<*>.await() = suspendCancellableCoroutine<Unit> { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                if (continuation.isActive) continuation.resume(Unit)
            } else {
                if (continuation.isActive) {
                    continuation.resumeWithException(
                        (task.exception ?: IllegalStateException("Authentication failed.")).toAuthenticationException()
                    )
                }
            }
        }
    }

private fun Throwable.toAuthenticationException(): Throwable {
    val firebaseErrorCode = (this as? FirebaseAuthException)?.errorCode ?: return this
    val failure = when (firebaseErrorCode) {
        "ERROR_INVALID_EMAIL" -> AuthenticationFailure.INVALID_EMAIL
        "ERROR_EMAIL_ALREADY_IN_USE" -> AuthenticationFailure.EMAIL_IN_USE
        "ERROR_WEAK_PASSWORD" -> AuthenticationFailure.WEAK_PASSWORD
        "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL" -> AuthenticationFailure.INVALID_CREDENTIALS
        "ERROR_NETWORK_REQUEST_FAILED" -> AuthenticationFailure.NETWORK
        "ERROR_TOO_MANY_REQUESTS" -> AuthenticationFailure.RATE_LIMITED
        else -> AuthenticationFailure.UNKNOWN
    }
    return AuthenticationException(failure, this)
}
