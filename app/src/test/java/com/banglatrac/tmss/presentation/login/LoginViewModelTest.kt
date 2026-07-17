package com.banglatrac.tmss.presentation.login

import com.banglatrac.tmss.R
import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.usecase.LoginUseCase
import com.banglatrac.tmss.testing.TestAuthRepository
import com.banglatrac.tmss.utils.FakeResourceProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        authRepository: TestAuthRepository = TestAuthRepository()
    ): LoginViewModel = LoginViewModel(LoginUseCase(authRepository), FakeResourceProvider())

    @Test
    fun `submit with valid credentials navigates to dashboard`() = runTest {
        val repo = TestAuthRepository()
        val viewModel = createViewModel(repo)
        viewModel.onUsernameChange("tofiq.akbar@btracsl.com")
        viewModel.onPasswordChange("demo1234")

        viewModel.submit()
        assertTrue(viewModel.uiState.value.isLoading)
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(LoginEvent.NavigateToDashboard, viewModel.events.first())
        assertEquals("tofiq.akbar@btracsl.com", repo.lastUsername)
    }

    @Test
    fun `submit with blank fields shows validation error without calling repository`() = runTest {
        val repo = TestAuthRepository()
        val viewModel = createViewModel(repo)

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("res_${R.string.login_error_required_fields}", viewModel.uiState.value.errorMessage)
        assertNull(repo.lastUsername)
    }

    @Test
    fun `submit with invalid credentials shows server error message`() = runTest {
        val repo = TestAuthRepository(loginResult = ApiResult.Error("Username/Password is invalid!"))
        val viewModel = createViewModel(repo)
        viewModel.onUsernameChange("wrong@user.com")
        viewModel.onPasswordChange("wrongpass")

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Username/Password is invalid!", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `submit when offline shows offline message`() = runTest {
        val repo = TestAuthRepository(loginResult = ApiResult.Offline())
        val viewModel = createViewModel(repo)
        viewModel.onUsernameChange("tofiq.akbar@btracsl.com")
        viewModel.onPasswordChange("demo1234")

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("No internet connection available", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `changing username clears previous error`() = runTest {
        val repo = TestAuthRepository(loginResult = ApiResult.Error("Username/Password is invalid!"))
        val viewModel = createViewModel(repo)
        viewModel.onUsernameChange("wrong@user.com")
        viewModel.onPasswordChange("wrongpass")
        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Username/Password is invalid!", viewModel.uiState.value.errorMessage)

        viewModel.onUsernameChange("wrong2@user.com")

        assertNull(viewModel.uiState.value.errorMessage)
    }
}
