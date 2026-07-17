package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.Session
import com.banglatrac.tmss.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): ApiResult<Session> {
        return repository.login(username, password)
    }
}
