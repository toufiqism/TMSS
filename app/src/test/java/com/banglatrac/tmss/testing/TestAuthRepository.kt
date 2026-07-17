package com.banglatrac.tmss.testing

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.Session
import com.banglatrac.tmss.domain.model.User
import com.banglatrac.tmss.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

val sampleUser = User(id = "1", name = "Md. Tofiq Akbar", designation = "Senior Engineer", email = "tofiq.akbar@btracsl.com")
val sampleSession = Session(token = "test-token", user = sampleUser)

class TestAuthRepository(
    private var loginResult: ApiResult<Session> = ApiResult.Success(sampleSession),
    override val session: Flow<Session?> = flowOf(null)
) : AuthRepository {

    var lastUsername: String? = null
        private set
    var lastPassword: String? = null
        private set
    var logoutCalled: Boolean = false
        private set

    fun setLoginResult(result: ApiResult<Session>) {
        loginResult = result
    }

    override suspend fun login(username: String, password: String): ApiResult<Session> {
        lastUsername = username
        lastPassword = password
        return loginResult
    }

    override suspend fun logout() {
        logoutCalled = true
    }
}
