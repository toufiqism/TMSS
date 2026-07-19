package com.banglatrac.tmss.presentation.nav

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.banglatrac.tmss.R
import com.banglatrac.tmss.presentation.dashboard.DashboardScreen
import com.banglatrac.tmss.presentation.login.LoginScreen
import com.banglatrac.tmss.presentation.requisition.create.NewRequisitionScreen
import com.banglatrac.tmss.presentation.requisition.list.RequisitionListScreen
import com.banglatrac.tmss.presentation.splash.SplashScreen
import com.banglatrac.tmss.ui.theme.TmsTextDark
import kotlinx.coroutines.delay

@Composable
fun TmssApp(modifier: Modifier = Modifier, sessionViewModel: SessionViewModel = hiltViewModel()) {
    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()

    // Hold the splash for a minimum duration so the rotating logo is actually seen, even when the
    // session resolves in a single frame (returning users). The app proceeds only once BOTH the
    // minimum has elapsed AND the session is resolved.
    var minSplashElapsed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SPLASH_MIN_DURATION_MS)
        minSplashElapsed = true
    }

    val state = sessionState
    if (state !is SessionState.Resolved || !minSplashElapsed) {
        SplashScreen(modifier)
    } else {
        // Keyed on auth state so the back stack is rebuilt (and cleared) on login/logout,
        // rather than reusing a NavDisplay whose backStack was seeded for the other state.
        key(state.isAuthenticated) {
            TmssNavHost(
                startDestination = if (state.isAuthenticated) Route.Dashboard else Route.Login,
                userName = state.userName,
                userDesignation = state.userDesignation,
                onLogout = sessionViewModel::logout,
                modifier = modifier
            )
        }
    }
}

private const val SPLASH_MIN_DURATION_MS = 2000L

@Composable
private fun TmssNavHost(
    startDestination: Route,
    userName: String?,
    userDesignation: String?,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(startDestination)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
        entryProvider = entryProvider {
            entry<Route.Login> {
                LoginScreen(
                    onLoginSuccess = {
                        backStack.clear()
                        backStack.add(Route.Dashboard)
                    }
                )
            }
            entry<Route.Dashboard> {
                AppShell(
                    currentRoute = Route.Dashboard,
                    userName = userName,
                    userDesignation = userDesignation,
                    onNavigate = { route -> if (route != Route.Dashboard) backStack.add(route) },
                    onLogout = onLogout
                ) {
                    DashboardScreen(
                        onViewAllRequisitions = { backStack.add(Route.RequisitionList) },
                        onRequisitionNow = { backStack.add(Route.NewRequisition) }
                    )
                }
            }
            entry<Route.RequisitionList> {
                AppShell(
                    currentRoute = Route.RequisitionList,
                    userName = userName,
                    userDesignation = userDesignation,
                    onNavigate = { route ->
                        if (route == Route.Dashboard) {
                            backStack.clear()
                            backStack.add(Route.Dashboard)
                        }
                    },
                    onLogout = onLogout,
                    topBarTitle = {
                        Text(
                            text = stringResource(R.string.requisition_list_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TmsTextDark
                        )
                    },
                    showNotificationBell = false
                ) {
                    RequisitionListScreen(onNewRequisition = { backStack.add(Route.NewRequisition) })
                }
            }
            entry<Route.NewRequisition> {
                NewRequisitionScreen(
                    onBack = { backStack.removeAt(backStack.lastIndex) },
                    onSubmitted = { backStack.removeAt(backStack.lastIndex) }
                )
            }
        }
    )
}
