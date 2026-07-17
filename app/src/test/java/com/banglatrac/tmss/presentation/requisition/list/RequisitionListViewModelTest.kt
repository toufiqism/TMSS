package com.banglatrac.tmss.presentation.requisition.list

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.core.SessionExpirationHandler
import com.banglatrac.tmss.domain.model.RequisitionSortField
import com.banglatrac.tmss.domain.model.RequisitionStatus
import com.banglatrac.tmss.domain.usecase.CancelRequisitionUseCase
import com.banglatrac.tmss.domain.usecase.GetRequisitionsUseCase
import com.banglatrac.tmss.testing.TestAuthRepository
import com.banglatrac.tmss.testing.TestRequisitionRepository
import com.banglatrac.tmss.testing.sampleRequisition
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
class RequisitionListViewModelTest {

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
    ) = RequisitionListViewModel(
        getRequisitionsUseCase = GetRequisitionsUseCase(requisitionRepository),
        cancelRequisitionUseCase = CancelRequisitionUseCase(requisitionRepository),
        sessionExpirationHandler = SessionExpirationHandler(authRepository),
        resourceProvider = FakeResourceProvider()
    )

    @Test
    fun `init loads first page`() = runTest {
        val items = listOf(sampleRequisition(id = "r1"), sampleRequisition(id = "r2"))
        val repo = TestRequisitionRepository(getRequisitionsResult = ApiResult.Success(items))
        val viewModel = createViewModel(repo)

        assertTrue(viewModel.uiState.value.isInitialLoading)
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isInitialLoading)
        assertEquals(items, viewModel.uiState.value.items)
        assertEquals(1, repo.lastFilter?.page)
    }

    @Test
    fun `search query change debounces then refreshes with query`() = runTest {
        val repo = TestRequisitionRepository(getRequisitionsResult = ApiResult.Success(emptyList()))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.onSearchQueryChange("air")
        viewModel.onSearchQueryChange("airport")
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("airport", repo.lastFilter?.searchQuery)
    }

    @Test
    fun `loadNextPage appends items when a full page was returned`() = runTest {
        val firstPage = List(10) { sampleRequisition(id = "p1-$it") }
        val repo = TestRequisitionRepository(getRequisitionsResult = ApiResult.Success(firstPage))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.hasMore)

        val secondPage = List(4) { sampleRequisition(id = "p2-$it") }
        repo.setGetRequisitionsResult(ApiResult.Success(secondPage))
        viewModel.loadNextPage()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(14, viewModel.uiState.value.items.size)
        assertEquals(2, repo.lastFilter?.page)
        assertFalse(viewModel.uiState.value.hasMore)
    }

    @Test
    fun `loadNextPage does nothing once hasMore is false`() = runTest {
        val shortPage = listOf(sampleRequisition(id = "only"))
        val repo = TestRequisitionRepository(getRequisitionsResult = ApiResult.Success(shortPage))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.hasMore)

        viewModel.loadNextPage()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.items.size)
        assertEquals(1, repo.lastFilter?.page) // never asked for page 2
    }

    @Test
    fun `cancelRequisition success removes item from list`() = runTest {
        val pending = sampleRequisition(id = "cancelme", status = RequisitionStatus.PENDING)
        val repo = TestRequisitionRepository(
            getRequisitionsResult = ApiResult.Success(listOf(pending)),
            cancelResult = ApiResult.Success(Unit)
        )
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cancelRequisition("cancelme")
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.items.none { it.id == "cancelme" })
        assertEquals("cancelme", repo.lastCancelId)
    }

    @Test
    fun `cancelRequisition failure keeps item and emits message`() = runTest {
        val pending = sampleRequisition(id = "keepme", status = RequisitionStatus.PENDING)
        val repo = TestRequisitionRepository(
            getRequisitionsResult = ApiResult.Success(listOf(pending)),
            cancelResult = ApiResult.Error("Only pending requisitions can be cancelled")
        )
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.cancelRequisition("keepme")
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.items.any { it.id == "keepme" })
        assertEquals(
            RequisitionListEvent.ShowMessage("Only pending requisitions can be cancelled"),
            viewModel.events.first()
        )
    }

    @Test
    fun `onSortChange toggles direction on same field, resets on new field`() = runTest {
        val repo = TestRequisitionRepository(getRequisitionsResult = ApiResult.Success(emptyList()))
        val viewModel = createViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(RequisitionSortField.DATE, viewModel.uiState.value.sortBy)
        assertTrue(viewModel.uiState.value.sortDescending)

        viewModel.onSortChange(RequisitionSortField.DATE)
        dispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.sortDescending)

        viewModel.onSortChange(RequisitionSortField.STATUS)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(RequisitionSortField.STATUS, viewModel.uiState.value.sortBy)
        assertTrue(viewModel.uiState.value.sortDescending)
    }

    @Test
    fun `session expiry during list load clears session and emits event`() = runTest {
        val repo = TestRequisitionRepository(getRequisitionsResult = ApiResult.Logout("Session expired", 401))
        val authRepo = TestAuthRepository()
        val viewModel = createViewModel(repo, authRepo)
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(authRepo.logoutCalled)
        assertEquals(RequisitionListEvent.SessionExpired("Session expired"), viewModel.events.first())
    }
}
