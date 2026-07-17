package com.banglatrac.tmss.presentation.requisition.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.banglatrac.tmss.R
import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.core.SessionExpirationHandler
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionListFilter
import com.banglatrac.tmss.domain.model.RequisitionSortField
import com.banglatrac.tmss.domain.usecase.CancelRequisitionUseCase
import com.banglatrac.tmss.domain.usecase.GetRequisitionsUseCase
import com.banglatrac.tmss.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

private const val PAGE_SIZE = 10
private const val SEARCH_DEBOUNCE_MS = 400L

data class RequisitionListUiState(
    val searchQuery: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val sortBy: RequisitionSortField = RequisitionSortField.DATE,
    val sortDescending: Boolean = true,
    val items: List<Requisition> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val hasMore: Boolean = true,
    val errorMessage: String? = null
) {
    /** Valid only while hasMore is true, since that's the only time it's read (see loadNextPage). */
    internal val nextPageToLoad: Int get() = (items.size / PAGE_SIZE) + 1
}

sealed interface RequisitionListEvent {
    data class ShowMessage(val message: String) : RequisitionListEvent
    data class SessionExpired(val message: String) : RequisitionListEvent
}

@HiltViewModel
class RequisitionListViewModel @Inject constructor(
    private val getRequisitionsUseCase: GetRequisitionsUseCase,
    private val cancelRequisitionUseCase: CancelRequisitionUseCase,
    private val sessionExpirationHandler: SessionExpirationHandler,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequisitionListUiState())
    val uiState: StateFlow<RequisitionListUiState> = _uiState.asStateFlow()

    private val _events = Channel<RequisitionListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            refresh()
        }
    }

    fun onDateRangeChange(start: LocalDate?, end: LocalDate?) {
        _uiState.update { it.copy(startDate = start, endDate = end) }
        refresh()
    }

    fun onSortChange(field: RequisitionSortField) {
        _uiState.update { state ->
            if (state.sortBy == field) {
                state.copy(sortDescending = !state.sortDescending)
            } else {
                state.copy(sortBy = field, sortDescending = true)
            }
        }
        refresh()
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                startDate = null,
                endDate = null,
                sortBy = RequisitionSortField.DATE,
                sortDescending = true
            )
        }
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        _uiState.update { it.copy(isRefreshing = true, isInitialLoading = it.items.isEmpty(), errorMessage = null) }
        loadJob = viewModelScope.launch {
            val result = getRequisitionsUseCase(filterFor(page = 1))
            applyPageResult(result, page = 1, append = false)
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || state.isRefreshing || !state.hasMore) return
        _uiState.update { it.copy(isLoadingMore = true) }
        loadJob = viewModelScope.launch {
            val nextPage = state.nextPageToLoad
            val result = getRequisitionsUseCase(filterFor(page = nextPage))
            applyPageResult(result, page = nextPage, append = true)
        }
    }

    fun cancelRequisition(id: String) {
        viewModelScope.launch {
            when (val result = cancelRequisitionUseCase(id)) {
                is ApiResult.Success -> {
                    _uiState.update { state -> state.copy(items = state.items.filterNot { it.id == id }) }
                }
                is ApiResult.Error -> _events.send(
                    RequisitionListEvent.ShowMessage(result.message ?: resourceProvider.getString(R.string.requisition_list_cancel_failed))
                )
                is ApiResult.Offline -> _events.send(RequisitionListEvent.ShowMessage(result.message))
                is ApiResult.Maintenance -> _events.send(RequisitionListEvent.ShowMessage(result.message))
                is ApiResult.Logout -> {
                    sessionExpirationHandler.handle()
                    _events.send(RequisitionListEvent.SessionExpired(result.message))
                }
            }
        }
    }

    private suspend fun applyPageResult(result: ApiResult<List<Requisition>>, page: Int, append: Boolean) {
        when (result) {
            is ApiResult.Success -> _uiState.update { state ->
                val items = if (append) state.items + result.response else result.response
                state.copy(
                    items = items,
                    isInitialLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    hasMore = result.response.size == PAGE_SIZE,
                    errorMessage = null
                )
            }
            is ApiResult.Error -> _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    errorMessage = result.message ?: resourceProvider.getString(R.string.requisition_list_load_failed)
                )
            }
            is ApiResult.Offline -> _uiState.update {
                it.copy(isInitialLoading = false, isRefreshing = false, isLoadingMore = false, errorMessage = result.message)
            }
            is ApiResult.Maintenance -> _uiState.update {
                it.copy(isInitialLoading = false, isRefreshing = false, isLoadingMore = false, errorMessage = result.message)
            }
            is ApiResult.Logout -> {
                sessionExpirationHandler.handle()
                _uiState.update { it.copy(isInitialLoading = false, isRefreshing = false, isLoadingMore = false) }
                _events.send(RequisitionListEvent.SessionExpired(result.message))
            }
        }
    }

    private fun filterFor(page: Int): RequisitionListFilter {
        val state = _uiState.value
        return RequisitionListFilter(
            startDate = state.startDate?.atStartOfDay(),
            endDate = state.endDate?.atTime(23, 59, 59),
            searchQuery = state.searchQuery,
            page = page,
            pageSize = PAGE_SIZE,
            sortBy = state.sortBy,
            sortDescending = state.sortDescending
        )
    }
}
