package com.banglatrac.tmss.presentation.requisition.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.banglatrac.tmss.R
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.LoadingCapacity
import com.banglatrac.tmss.domain.model.RequiredFor
import com.banglatrac.tmss.domain.model.RequisitionUserType
import com.banglatrac.tmss.domain.model.UsedType
import com.banglatrac.tmss.domain.model.VehicleType
import com.banglatrac.tmss.presentation.common.DateTimeField
import com.banglatrac.tmss.ui.theme.PillShape
import com.banglatrac.tmss.ui.theme.TmsBorder
import com.banglatrac.tmss.ui.theme.TmsGreen
import com.banglatrac.tmss.ui.theme.TmsInputBackground
import com.banglatrac.tmss.ui.theme.TmsSurfaceWhite
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRequisitionScreen(
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewRequisitionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                NewRequisitionEvent.Submitted -> onSubmitted()
                is NewRequisitionEvent.SessionExpired -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.new_requisition_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TmsTextDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TmsTextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TmsSurfaceWhite)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            PillSegmentedToggle(
                selected = uiState.formType,
                onSelect = viewModel::switchFormType,
                modifier = Modifier.padding(20.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                if (uiState.submitError != null) {
                    Text(
                        text = uiState.submitError!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )
                }
                when (uiState.formType) {
                    RequisitionFormType.PASSENGER -> PassengerFormFields(uiState, viewModel)
                    RequisitionFormType.LOGISTICS -> LogisticsFormFields(uiState, viewModel)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            Button(
                onClick = viewModel::submit,
                enabled = !uiState.isSubmitting,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(containerColor = TmsGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .heightIn(min = 52.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(R.string.new_requisition_submit),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PillSegmentedToggle(
    selected: RequisitionFormType,
    onSelect: (RequisitionFormType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(TmsSurfaceWhite, PillShape)
            .border(width = 1.5.dp, color = TmsBorder, shape = PillShape)
            .padding(4.dp)
    ) {
        SegmentPill(
            label = stringResource(R.string.new_requisition_toggle_passenger),
            selected = selected == RequisitionFormType.PASSENGER,
            onClick = { onSelect(RequisitionFormType.PASSENGER) },
            modifier = Modifier.weight(1f)
        )
        SegmentPill(
            label = stringResource(R.string.new_requisition_toggle_logistics),
            selected = selected == RequisitionFormType.LOGISTICS,
            onClick = { onSelect(RequisitionFormType.LOGISTICS) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SegmentPill(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(if (selected) TmsGreen else Color.Transparent, PillShape)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) TmsSurfaceWhite else TmsTextMutedAlt,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, fontSize = 13.5.sp)
        )
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = TmsGreen,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier.padding(top = 22.dp, bottom = 8.dp)
    )
}

@Composable
private fun PassengerFormFields(uiState: NewRequisitionUiState, viewModel: NewRequisitionViewModel) {
    val form = uiState.passengerForm
    val errors = uiState.fieldErrors
    val fieldSpacing = Modifier.padding(top = 12.dp)

    SectionHeader(stringResource(R.string.new_requisition_section_trip_details))
    DateTimeField(
        label = stringResource(R.string.new_requisition_field_pickup_datetime),
        value = form.pickupDateTime,
        onValueChange = viewModel::onPassengerPickupDateTimeChange,
        isError = errors.containsKey(FormField.PICKUP_DATE_TIME),
        errorText = errors[FormField.PICKUP_DATE_TIME]
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_pickup_location),
        value = form.pickupLocation,
        onValueChange = viewModel::onPassengerPickupLocationChange,
        error = errors[FormField.PICKUP_LOCATION],
        modifier = fieldSpacing
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_drop_location),
        value = form.dropLocation,
        onValueChange = viewModel::onPassengerDropLocationChange,
        error = errors[FormField.DROP_LOCATION],
        modifier = fieldSpacing
    )
    DropdownField(
        label = stringResource(R.string.new_requisition_field_used_type),
        options = UsedType.entries,
        selected = form.usedType,
        labelFor = { it.label },
        onSelect = viewModel::onUsedTypeChange,
        modifier = fieldSpacing
    )

    SectionHeader(stringResource(R.string.new_requisition_section_passenger_details))
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_customer_name),
        value = form.customerName,
        onValueChange = viewModel::onPassengerCustomerNameChange,
        error = errors[FormField.CUSTOMER_NAME]
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_number_of_persons),
        value = form.numberOfPersons,
        onValueChange = viewModel::onNumberOfPersonsChange,
        error = errors[FormField.NUMBER_OF_PERSONS],
        keyboardType = KeyboardType.Number,
        modifier = fieldSpacing
    )
    DropdownField(
        label = stringResource(R.string.new_requisition_field_required_for),
        options = RequiredFor.entries,
        selected = form.requiredFor,
        labelFor = { it.label },
        onSelect = viewModel::onRequiredForChange,
        modifier = fieldSpacing
    )
    if (form.requiredFor == RequiredFor.SOMEONE_ELSE) {
        Column(modifier = fieldSpacing) {
            Text(stringResource(R.string.new_requisition_field_user_type), style = MaterialTheme.typography.bodySmall, color = TmsTextMutedAlt)
            Spacer(modifier = Modifier.height(8.dp))
            RadioRow(
                options = RequisitionUserType.entries,
                selected = form.userType,
                labelFor = { it.label },
                onSelect = viewModel::onUserTypeChange
            )
        }
        EmployeePicker(
            query = uiState.employeeSearchQuery,
            results = uiState.employeeSearchResults,
            selected = form.selectedEmployees,
            isSearching = uiState.isSearchingEmployees,
            error = errors[FormField.EMPLOYEES],
            onQueryChange = viewModel::onEmployeeSearchQueryChange,
            onToggle = viewModel::toggleEmployeeSelection,
            modifier = fieldSpacing
        )
    }

    SectionHeader(stringResource(R.string.new_requisition_section_purpose))
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_purpose),
        value = form.purpose,
        onValueChange = viewModel::onPurposeChange,
        error = errors[FormField.PURPOSE]
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_remarks),
        value = form.remarks,
        onValueChange = viewModel::onPassengerRemarksChange,
        singleLine = false,
        modifier = fieldSpacing
    )
}

@Composable
private fun LogisticsFormFields(uiState: NewRequisitionUiState, viewModel: NewRequisitionViewModel) {
    val form = uiState.logisticsForm
    val errors = uiState.fieldErrors
    val fieldSpacing = Modifier.padding(top = 12.dp)

    SectionHeader(stringResource(R.string.new_requisition_section_vehicle_details))
    RadioRow(
        options = VehicleType.entries,
        selected = form.vehicleType,
        labelFor = { it.label },
        onSelect = viewModel::onVehicleTypeChange
    )
    DropdownField(
        label = stringResource(R.string.new_requisition_field_loading_capacity),
        options = LoadingCapacity.entries,
        selected = form.loadingCapacity,
        labelFor = { it.label },
        onSelect = viewModel::onLoadingCapacityChange,
        modifier = fieldSpacing
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_goods_weight),
        value = form.goodsWeight,
        onValueChange = viewModel::onGoodsWeightChange,
        error = errors[FormField.GOODS_WEIGHT],
        modifier = fieldSpacing
    )

    SectionHeader(stringResource(R.string.new_requisition_section_trip_details))
    DateTimeField(
        label = stringResource(R.string.new_requisition_field_pickup_datetime),
        value = form.pickupDateTime,
        onValueChange = viewModel::onLogisticsPickupDateTimeChange,
        isError = errors.containsKey(FormField.PICKUP_DATE_TIME),
        errorText = errors[FormField.PICKUP_DATE_TIME]
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_pickup_location),
        value = form.pickupLocation,
        onValueChange = viewModel::onLogisticsPickupLocationChange,
        error = errors[FormField.PICKUP_LOCATION],
        modifier = fieldSpacing
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_drop_location),
        value = form.dropLocation,
        onValueChange = viewModel::onLogisticsDropLocationChange,
        error = errors[FormField.DROP_LOCATION],
        modifier = fieldSpacing
    )

    SectionHeader(stringResource(R.string.new_requisition_section_requester_details))
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_customer_name),
        value = form.customerName,
        onValueChange = viewModel::onLogisticsCustomerNameChange,
        error = errors[FormField.CUSTOMER_NAME]
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_user_department),
        value = form.userDepartment,
        onValueChange = viewModel::onUserDepartmentChange,
        error = errors[FormField.USER_DEPARTMENT],
        modifier = fieldSpacing
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_store_name),
        value = form.storeName,
        onValueChange = viewModel::onStoreNameChange,
        error = errors[FormField.STORE_NAME],
        modifier = fieldSpacing
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_goods_details),
        value = form.goodsDetails,
        onValueChange = viewModel::onGoodsDetailsChange,
        error = errors[FormField.GOODS_DETAILS],
        singleLine = false,
        modifier = fieldSpacing
    )
    TmsTextField(
        label = stringResource(R.string.new_requisition_field_remarks),
        value = form.remarks,
        onValueChange = viewModel::onLogisticsRemarksChange,
        singleLine = false,
        modifier = fieldSpacing
    )
}

@Composable
private fun TmsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(label) },
        singleLine = singleLine,
        isError = error != null,
        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.small,
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = TmsInputBackground,
            focusedContainerColor = TmsInputBackground,
            unfocusedIndicatorColor = TmsBorder,
            focusedIndicatorColor = TmsBorder,
            unfocusedTextColor = TmsTextDark,
            focusedTextColor = TmsTextDark
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmployeePicker(
    query: String,
    results: List<Employee>,
    selected: List<Employee>,
    isSearching: Boolean,
    error: String?,
    onQueryChange: (String) -> Unit,
    onToggle: (Employee) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(stringResource(R.string.new_requisition_field_select_employees), style = MaterialTheme.typography.bodySmall, color = TmsTextMutedAlt)
        if (selected.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                selected.forEach { employee ->
                    InputChip(
                        selected = true,
                        onClick = { onToggle(employee) },
                        label = { Text(employee.name) }
                    )
                }
            }
        }
        Box {
            TextField(
                value = query,
                onValueChange = {
                    onQueryChange(it)
                    expanded = true
                },
                placeholder = { Text(stringResource(R.string.new_requisition_field_select_employees)) },
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                trailingIcon = if (isSearching) {
                    { CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp) }
                } else null,
                shape = MaterialTheme.shapes.small,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = TmsInputBackground,
                    focusedContainerColor = TmsInputBackground,
                    unfocusedIndicatorColor = TmsBorder,
                    focusedIndicatorColor = TmsBorder,
                    unfocusedTextColor = TmsTextDark,
                    focusedTextColor = TmsTextDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded = expanded && results.isNotEmpty(), onDismissRequest = { expanded = false }) {
                results.forEach { employee ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(employee.name)
                                Text(
                                    "${employee.designation}, ${employee.department}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        },
                        onClick = {
                            onToggle(employee)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
