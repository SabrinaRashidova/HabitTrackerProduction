package com.sabrina.habittrackerproduction.domain.repository

import com.sabrina.habittrackerproduction.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthenticationRepository {
    val authState: Flow<AuthUser?>

    suspend fun signInWithEmail(email: String, password: String): AuthUser
    suspend fun createAccount(email: String, password: String): AuthUser
    suspend fun resendEmailVerification()
    suspend fun refreshCurrentUser(): AuthUser?
    suspend fun reauthenticateWithEmail(password: String)
    suspend fun reauthenticateWithGoogleIdToken(idToken: String)
    suspend fun deleteCurrentAccount()
    suspend fun sendPasswordReset(email: String)
    suspend fun signInWithGoogleIdToken(idToken: String): AuthUser
    fun signOut()
}
