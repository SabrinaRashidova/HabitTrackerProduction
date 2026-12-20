package com.sabrina.habittrackerproduction.domain.usecase.account

import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import javax.inject.Inject

/** Reauthenticates first, then removes account-owned data before deleting Firebase Auth. */
class DeleteAccount @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(userId: String, password: String? = null, googleIdToken: String? = null) {
        require((password != null) xor (googleIdToken != null)) { "Choose exactly one account reauthentication method." }
        if (password != null) authenticationRepository.reauthenticateWithEmail(password)
        else authenticationRepository.reauthenticateWithGoogleIdToken(requireNotNull(googleIdToken))

        habitRepository.deleteUserData(userId)
        authenticationRepository.deleteCurrentAccount()
    }
}
