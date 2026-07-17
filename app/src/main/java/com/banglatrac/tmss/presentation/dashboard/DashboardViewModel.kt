package com.banglatrac.tmss.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.banglatrac.tmss.R
import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.core.SessionExpirationHandler
import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.usecase.GetDashboardSummaryUseCase
import com.banglatrac.tmss.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(val summary: DashboardSummary, val isRefreshing: Boolean = false) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}

sealed interface DashboardEvent {
    data class SessionExpired(val message: String) : DashboardEvent
    data class RefreshFailed(val message: String) : DashboardEvent
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase,
    private val sessionExpirationHandler: SessionExpirationHandler,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    /** Full-screen loading spinner: initial load and error-state retry. */
    fun load() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            fetch()
        }
    }

    /** Pull-to-refresh: keeps the existing summary on screen while re-fetching. */
    fun refresh() {
        val current = _uiState.value
        if (current is DashboardUiState.Success) {
            _uiState.value = current.copy(isRefreshing = true)
        }
        viewModelScope.launch { fetch() }
    }

    private suspend fun fetch() {
        val hadDataBeforeFetch = _uiState.value is DashboardUiState.Success
        when (val result = getDashboardSummaryUseCase()) {
            is ApiResult.Success -> _uiState.value = DashboardUiState.Success(result.response)
            is ApiResult.Error -> onFetchFailed(
                hadDataBeforeFetch,
                result.message ?: resourceProvider.getString(R.string.dashboard_error_generic)
            )
            is ApiResult.Offline -> onFetchFailed(hadDataBeforeFetch, result.message)
            is ApiResult.Maintenance -> onFetchFailed(hadDataBeforeFetch, result.message)
            is ApiResult.Logout -> {
                sessionExpirationHandler.handle()
                clearRefreshingFlag()
                _events.send(DashboardEvent.SessionExpired(result.message))
            }
        }
    }

    private suspend fun onFetchFailed(hadDataBeforeFetch: Boolean, message: String) {
        if (hadDataBeforeFetch) {
            // Refresh failed but we still have a summary on screen — keep it, don't blow the
            // whole dashboard away for a transient error. Surface it as a one-shot message instead.
            clearRefreshingFlag()
            _events.send(DashboardEvent.RefreshFailed(message))
        } else {
            _uiState.value = DashboardUiState.Error(message)
        }
    }

    private fun clearRefreshingFlag() {
        _uiState.update { state -> if (state is DashboardUiState.Success) state.copy(isRefreshing = false) else state }
    }
}
