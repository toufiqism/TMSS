package com.banglatrac.tmss.presentation.requisition.list

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.banglatrac.tmss.R
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionStatus
import com.banglatrac.tmss.presentation.common.RequisitionRow
import com.banglatrac.tmss.ui.theme.PillShape
import com.banglatrac.tmss.ui.theme.TmsBorder
import com.banglatrac.tmss.ui.theme.TmsDestructiveRed
import com.banglatrac.tmss.ui.theme.TmsDivider
import com.banglatrac.tmss.ui.theme.TmsGreen
import com.banglatrac.tmss.ui.theme.TmsGreenLight
import com.banglatrac.tmss.ui.theme.TmsSurfaceWhite
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt
import com.banglatrac.tmss.ui.theme.TmsTextSubtle
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val chipDateFormatter = DateTimeFormatter.ofPattern("dd MMM")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequisitionListScreen(
    onNewRequisition: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RequisitionListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingCancelId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is RequisitionListEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is RequisitionListEvent.SessionExpired -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(color = TmsSurfaceWhite, tonalElevation = 0.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onNewRequisition,
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(containerColor = TmsGreen)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.requisition_list_new_fab))
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            SearchAndFilters(
                searchQuery = uiState.searchQuery,
                startDate = uiState.startDate,
                endDate = uiState.endDate,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onDateRangeChange = viewModel::onDateRangeChange,
                onReset = viewModel::resetFilters
            )

            when {
                uiState.isInitialLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                uiState.items.isEmpty() && uiState.errorMessage != null -> EmptyOrErrorState(uiState.errorMessage!!)
                uiState.items.isEmpty() -> EmptyOrErrorState(stringResource(R.string.requisition_list_empty))
                else -> RequisitionListContent(
                    items = uiState.items,
                    isLoadingMore = uiState.isLoadingMore,
                    onLoadMore = viewModel::loadNextPage,
                    onCancelRequested = { id -> pendingCancelId = id }
                )
            }
        }
    }

    val cancelId = pendingCancelId
    if (cancelId != null) {
        AlertDialog(
            onDismissRequest = { pendingCancelId = null },
            title = { Text(stringResource(R.string.requisition_list_cancel_confirm_title)) },
            text = { Text(stringResource(R.string.requisition_list_cancel_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cancelRequisition(cancelId)
                    pendingCancelId = null
                }) { Text(stringResource(R.string.requisition_list_cancel_confirm_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelId = null }) {
                    Text(stringResource(R.string.requisition_list_cancel_confirm_no))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchAndFilters(
    searchQuery: String,
    startDate: LocalDate?,
    endDate: LocalDate?,
    onSearchQueryChange: (String) -> Unit,
    onDateRangeChange: (LocalDate?, LocalDate?) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var datePickerTarget by remember { mutableStateOf<DatePickerTarget?>(null) }
    var rangeError by remember { mutableStateOf<String?>(null) }
    val dateRangeInvalidMessage = stringResource(R.string.requisition_list_date_range_invalid)

    Column(modifier = modifier.padding(20.dp)) {
        TextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(stringResource(R.string.requisition_list_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TmsTextSubtle) },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = TmsSurfaceWhite,
                unfocusedContainerColor = TmsSurfaceWhite,
                focusedIndicatorColor = TmsBorder,
                unfocusedIndicatorColor = TmsBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterPillChip(
                label = startDate?.format(chipDateFormatter) ?: "From",
                onClick = { datePickerTarget = DatePickerTarget.START }
            )
            FilterPillChip(
                label = endDate?.format(chipDateFormatter) ?: "To",
                onClick = { datePickerTarget = DatePickerTarget.END }
            )
            androidx.compose.material3.VerticalDivider(color = TmsDivider, modifier = Modifier.height(20.dp))
            TextButton(onClick = {
                rangeError = null
                onReset()
            }) {
                Text(
                    stringResource(R.string.requisition_list_reset),
                    color = TmsGreen,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        if (rangeError != null) {
            Text(text = rangeError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }

    val target = datePickerTarget
    if (target != null) {
        val initialMillis = (if (target == DatePickerTarget.START) startDate else endDate)
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    val millis = state.selectedDateMillis
                    val picked = millis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    val newStart = if (target == DatePickerTarget.START) picked else startDate
                    val newEnd = if (target == DatePickerTarget.END) picked else endDate
                    if (newStart != null && newEnd != null && newEnd.isBefore(newStart)) {
                        rangeError = dateRangeInvalidMessage
                    } else {
                        rangeError = null
                        onDateRangeChange(newStart, newEnd)
                    }
                    datePickerTarget = null
                }) { Text(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { datePickerTarget = null }) { Text(stringResource(R.string.dialog_cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterPillChip(label: String, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TmsGreen, modifier = Modifier.size(15.dp)) },
        label = { Text(label, color = TmsGreen, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)) },
        shape = PillShape,
        border = null,
        colors = AssistChipDefaults.assistChipColors(containerColor = TmsGreenLight)
    )
}

private enum class DatePickerTarget { START, END }

@Composable
private fun EmptyOrErrorState(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, color = TmsTextMutedAlt, textAlign = TextAlign.Center)
    }
}

@Composable
private fun RequisitionListContent(
    items: List<Requisition>,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    onCancelRequested: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= layoutInfo.totalItemsCount - 3
        }.distinctUntilChanged().collectLatest { nearBottom ->
            if (nearBottom) onLoadMore()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(items, key = { _, item -> item.id }) { _, requisition ->
            RequisitionRow(
                requisition = requisition,
                trailingAction = if (requisition.status == RequisitionStatus.PENDING) {
                    {
                        Text(
                            text = stringResource(R.string.requisition_list_cancel),
                            color = TmsDestructiveRed,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .clickable(onClick = { onCancelRequested(requisition.id) })
                                .padding(4.dp)
                        )
                    }
                } else null
            )
        }
        if (isLoadingMore) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}
