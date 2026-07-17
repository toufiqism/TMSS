package com.banglatrac.tmss.core

import com.banglatrac.tmss.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single place that reacts to ApiResult.Logout: clears the persisted session so
 * SessionViewModel's Flow flips to unauthenticated and the nav host (keyed on that flag)
 * rebuilds its back stack at Login. ViewModels call this, then emit their own
 * SessionExpired(message) event so the current screen can surface why.
 */
@Singleton
class SessionExpirationHandler @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend fun handle() {
        authRepository.logout()
    }
}
