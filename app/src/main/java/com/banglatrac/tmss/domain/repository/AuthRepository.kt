package com.banglatrac.tmss.domain.repository

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<Session?>
    suspend fun login(username: String, password: String): ApiResult<Session>
    suspend fun logout()
}
