package com.banglatrac.tmss.data.repository

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.data.local.SessionLocalDataSource
import com.banglatrac.tmss.domain.model.Session
import com.banglatrac.tmss.domain.model.User
import com.banglatrac.tmss.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stands in for the real backend until it's available. Seeded with the current user's profile
 * (name/designation/email) but a demo password, not the real one, since that shouldn't live in
 * source. Swap the RepositoryModule @Binds target to a Retrofit-backed impl once the API exists.
 */
@Singleton
class FakeAuthRepository @Inject constructor(
    private val sessionLocalDataSource: SessionLocalDataSource
) : AuthRepository {

    private val seededUsername = "tofiq.akbar@btracsl.com"
    private val seededPassword = "demo1234"
    private val seededUser = User(
        id = "1",
        name = "Md. Tofiq Akbar",
        designation = "Senior Engineer",
        email = seededUsername
    )

    override val session: Flow<Session?> = sessionLocalDataSource.session

    override suspend fun login(username: String, password: String): ApiResult<Session> {
        delay(600)
        if (username.isBlank() || password.isBlank()) {
            return ApiResult.Error("Username/Password is invalid!")
        }
        if (username != seededUsername || password != seededPassword) {
            return ApiResult.Error("Username/Password is invalid!")
        }
        val session = Session(token = UUID.randomUUID().toString(), user = seededUser)
        sessionLocalDataSource.save(session)
        return ApiResult.Success(session)
    }

    override suspend fun logout() {
        sessionLocalDataSource.clear()
    }
}
