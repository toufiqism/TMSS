package com.banglatrac.tmss.presentation.dashboard

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.core.SessionExpirationHandler
import com.banglatrac.tmss.domain.usecase.GetDashboardSummaryUseCase
import com.banglatrac.tmss.testing.TestAuthRepository
import com.banglatrac.tmss.testing.TestRequisitionRepository
import com.banglatrac.tmss.testing.sampleDashboardSummary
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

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
        requisitionRepository: TestRequisitionRepository = TestRequisitionRepository(),
        authRepository: TestAuthRepository = TestAuthRepository()
    ) = DashboardViewModel(
        getDashboardSummaryUseCase = GetDashboardSummaryUseCase(requisitionRepository),
        sessionExpirationHandler = SessionExpirationHandler(authRepository),
        resourceProvider = FakeResourceProvider()
    )

    @Test
    fun `load starts in Loading state then resolves to Success`() = runTest {
        val summary = sampleDashboardSummary()
        val repo = TestRequisitionRepository(dashboardSummaryResult = ApiResult.Success(summary))
        val viewModel = createViewModel(repo)

        assertTrue(viewModel.uiState.value is DashboardUiState.Loading)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Success)
        assertEquals(summary, (state as DashboardUiState.Success).summary)
    }

    @Test
    fun `load on error exposes error message`() = runTest {
        val repo = TestRequisitionRepository(dashboardSummaryResult = ApiResult.Error("Server error"))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Error)
        assertEquals("Server error", (state as DashboardUiState.Error).message)
    }

    @Test
    fun `load when offline exposes offline message`() = runTest {
        val repo = TestRequisitionRepository(dashboardSummaryResult = ApiResult.Offline())
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Error)
        assertEquals("No internet connection available", (state as DashboardUiState.Error).message)
    }

    @Test
    fun `load when session expired clears session and emits event`() = runTest {
        val repo = TestRequisitionRepository(
            dashboardSummaryResult = ApiResult.Logout("Session expired", 401)
        )
        val authRepo = TestAuthRepository()
        val viewModel = createViewModel(repo, authRepo)
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(authRepo.logoutCalled)
        assertEquals(DashboardEvent.SessionExpired("Session expired"), viewModel.events.first())
    }

    @Test
    fun `retry after error re-fetches summary`() = runTest {
        val repo = TestRequisitionRepository(dashboardSummaryResult = ApiResult.Error("Server error"))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value is DashboardUiState.Error)

        val summary = sampleDashboardSummary()
        repo.setDashboardSummaryResult(ApiResult.Success(summary))
        viewModel.load()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Success)
        assertEquals(summary, (state as DashboardUiState.Success).summary)
    }

    @Test
    fun `refresh updates summary in place and clears isRefreshing`() = runTest {
        val initial = sampleDashboardSummary()
        val repo = TestRequisitionRepository(dashboardSummaryResult = ApiResult.Success(initial))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        val updated = sampleDashboardSummary().copy(pendingCount = 9)
        repo.setDashboardSummaryResult(ApiResult.Success(updated))
        viewModel.refresh()
        assertTrue((viewModel.uiState.value as DashboardUiState.Success).isRefreshing)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(updated, state.summary)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `refresh failure keeps stale summary on screen and emits RefreshFailed`() = runTest {
        val initial = sampleDashboardSummary()
        val repo = TestRequisitionRepository(dashboardSummaryResult = ApiResult.Success(initial))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        repo.setDashboardSummaryResult(ApiResult.Error("Server error"))
        viewModel.refresh()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Success)
        assertEquals(initial, (state as DashboardUiState.Success).summary)
        assertFalse(state.isRefreshing)
        assertEquals(DashboardEvent.RefreshFailed("Server error"), viewModel.events.first())
    }
}
