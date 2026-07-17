package com.banglatrac.tmss.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.banglatrac.tmss.R
import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.presentation.common.RequisitionRow
import com.banglatrac.tmss.ui.theme.PillShape
import com.banglatrac.tmss.ui.theme.TmsDivider
import com.banglatrac.tmss.ui.theme.TmsGreen
import com.banglatrac.tmss.ui.theme.TmsGreenLight
import com.banglatrac.tmss.ui.theme.TmsGreenLightAlt
import com.banglatrac.tmss.ui.theme.TmsStatusAllPurple
import com.banglatrac.tmss.ui.theme.TmsStatusAllPurpleBg
import com.banglatrac.tmss.ui.theme.TmsStatusApprovedGreen
import com.banglatrac.tmss.ui.theme.TmsStatusApprovedGreenBg
import com.banglatrac.tmss.ui.theme.TmsStatusAssignedTeal
import com.banglatrac.tmss.ui.theme.TmsStatusAssignedTealBg
import com.banglatrac.tmss.ui.theme.TmsStatusPendingOrange
import com.banglatrac.tmss.ui.theme.TmsStatusPendingOrangeBg
import com.banglatrac.tmss.ui.theme.TmsStatusRejectedRed
import com.banglatrac.tmss.ui.theme.TmsStatusRejectedRedBg
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onViewAllRequisitions: () -> Unit,
    onRequisitionNow: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is DashboardEvent.SessionExpired -> snackbarHostState.showSnackbar(event.message)
                is DashboardEvent.RefreshFailed -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (val state = uiState) {
            DashboardUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
            is DashboardUiState.Error -> ErrorState(message = state.message, onRetry = viewModel::load)
            is DashboardUiState.Success -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize()
            ) {
                DashboardContent(
                    summary = state.summary,
                    onViewAllRequisitions = onViewAllRequisitions,
                    onRequisitionNow = onRequisitionNow
                )
            }
        }
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = message, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.dashboard_retry)) }
        }
    }
}

@Composable
private fun DashboardContent(
    summary: DashboardSummary,
    onViewAllRequisitions: () -> Unit,
    onRequisitionNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item { HeroCard(onRequisitionNow = onRequisitionNow) }
        item { StatPanel(summary) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.dashboard_recent_requisitions),
                    style = MaterialTheme.typography.titleMedium,
                    color = TmsTextDark
                )
                TextButton(onClick = onViewAllRequisitions) {
                    Text(
                        stringResource(R.string.dashboard_view_all),
                        color = TmsGreen,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
        if (summary.recentRequisitions.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.dashboard_no_recent_requisitions),
                    color = TmsTextMutedAlt,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }
        } else {
            items(summary.recentRequisitions, key = { it.id }) { requisition: Requisition ->
                RequisitionRow(requisition = requisition)
            }
        }
    }
}

@Composable
private fun HeroCard(onRequisitionNow: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(TmsGreenLight, TmsGreenLightAlt)))
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(R.string.dashboard_need_vehicle_title),
                style = MaterialTheme.typography.titleLarge,
                color = TmsTextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.dashboard_need_vehicle_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TmsTextDark.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRequisitionNow,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(containerColor = TmsGreen)
            ) {
                Text(stringResource(R.string.dashboard_requisition_now))
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

private data class StatSpec(
    val count: Int,
    val labelRes: Int,
    val icon: Int,
    val tint: Color,
    val tintBg: Color
)

@Composable
private fun StatPanel(summary: DashboardSummary, modifier: Modifier = Modifier) {
    val gridSpecs = listOf(
        StatSpec(summary.allCount, R.string.dashboard_stat_all, R.drawable.ic_clipboard_list, TmsStatusAllPurple, TmsStatusAllPurpleBg),
        StatSpec(summary.approvedCount, R.string.dashboard_stat_approved, R.drawable.ic_calendar_check, TmsStatusApprovedGreen, TmsStatusApprovedGreenBg),
        StatSpec(summary.assignedCount, R.string.dashboard_stat_assigned, R.drawable.ic_check_square, TmsStatusAssignedTeal, TmsStatusAssignedTealBg),
        StatSpec(summary.pendingCount, R.string.dashboard_stat_pending, R.drawable.ic_clock_outline, TmsStatusPendingOrange, TmsStatusPendingOrangeBg)
    )
    val rejectedSpec = StatSpec(summary.rejectedCount, R.string.dashboard_stat_rejected, R.drawable.ic_times_circle, TmsStatusRejectedRed, TmsStatusRejectedRedBg)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, TmsDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column {
            for (rowStart in gridSpecs.indices step 2) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatCell(spec = gridSpecs[rowStart], modifier = Modifier.weight(1f))
                    VerticalDivider(color = TmsDivider)
                    StatCell(spec = gridSpecs[rowStart + 1], modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = TmsDivider)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatIconBadge(spec = rejectedSpec)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(text = rejectedSpec.count.toString(), style = MaterialTheme.typography.titleLarge, color = TmsTextDark)
                    Text(text = stringResource(rejectedSpec.labelRes), style = MaterialTheme.typography.bodySmall, color = TmsTextMutedAlt)
                }
            }
        }
    }
}

@Composable
private fun StatCell(spec: StatSpec, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(20.dp)) {
        StatIconBadge(spec = spec)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = spec.count.toString(), style = MaterialTheme.typography.titleLarge, color = TmsTextDark)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = stringResource(spec.labelRes), style = MaterialTheme.typography.bodySmall, color = TmsTextMutedAlt)
    }
}

@Composable
private fun StatIconBadge(spec: StatSpec) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(spec.tintBg, MaterialTheme.shapes.extraSmall),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(spec.icon),
            contentDescription = null,
            tint = spec.tint,
            modifier = Modifier.size(18.dp)
        )
    }
}
