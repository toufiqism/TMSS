package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.domain.model.Session
import com.banglatrac.tmss.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): Flow<Session?> = repository.session
}
