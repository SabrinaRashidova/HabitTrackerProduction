package com.sabrina.habittrackerproduction.data

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.sabrina.habittrackerproduction.domain.model.AuthUser
import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseAuthenticationRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthenticationRepository {
    override val authState: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.let { user ->
                AuthUser(user.uid, user.email, user.displayName)
            })
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthUser {
        firebaseAuth.signInWithEmailAndPassword(email, password).awaitAuthResult()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override suspend fun createAccount(email: String, password: String): AuthUser {
        firebaseAuth.createUserWithEmailAndPassword(email, password).awaitAuthResult()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override suspend fun sendPasswordReset(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).awaitCompletion()
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AuthUser {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential).awaitAuthResult()
        return firebaseAuth.currentUser.toAuthUser()
    }

    override fun signOut() = firebaseAuth.signOut()

    private fun com.google.firebase.auth.FirebaseUser?.toAuthUser(): AuthUser =
        this?.let { AuthUser(uid, email, displayName) }
            ?: error("Firebase completed authentication without an active user.")
}

private suspend fun Task<AuthResult>.awaitAuthResult(): AuthResult =
    suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let(continuation::resume)
                    ?: continuation.resumeWithException(IllegalStateException("Authentication returned no result."))
            } else {
                continuation.resumeWithException(task.exception ?: IllegalStateException("Authentication failed."))
            }
        }
    }

private suspend fun Task<Void>.awaitCompletion() = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) continuation.resume(Unit)
        else continuation.resumeWithException(task.exception ?: IllegalStateException("Request failed."))
    }
}
