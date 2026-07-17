package com.banglatrac.tmss.presentation.nav

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.banglatrac.tmss.domain.usecase.LogoutUseCase
import com.banglatrac.tmss.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SessionState {
    data object Loading : SessionState
    data class Resolved(
        val isAuthenticated: Boolean,
        val userName: String?,
        val userDesignation: String?
    ) : SessionState
}

@HiltViewModel
class SessionViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = observeSessionUseCase()
        .map<_, SessionState> { session ->
            SessionState.Resolved(
                isAuthenticated = session != null,
                userName = session?.user?.name,
                userDesignation = session?.user?.designation
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionState.Loading)

    fun logout() {
        viewModelScope.launch { logoutUseCase() }
    }
}
