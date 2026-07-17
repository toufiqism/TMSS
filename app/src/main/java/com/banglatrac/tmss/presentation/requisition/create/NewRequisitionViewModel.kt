package com.banglatrac.tmss.presentation.requisition.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.banglatrac.tmss.R
import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.core.SessionExpirationHandler
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.NewRequisitionRequest
import com.banglatrac.tmss.domain.model.RequiredFor
import com.banglatrac.tmss.domain.model.RequisitionUserType
import com.banglatrac.tmss.domain.model.UsedType
import com.banglatrac.tmss.domain.model.VehicleType
import com.banglatrac.tmss.domain.model.LoadingCapacity
import com.banglatrac.tmss.domain.usecase.SearchEmployeesUseCase
import com.banglatrac.tmss.domain.usecase.SubmitRequisitionUseCase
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
import java.time.LocalDateTime
import javax.inject.Inject

private const val EMPLOYEE_SEARCH_DEBOUNCE_MS = 300L

@HiltViewModel
class NewRequisitionViewModel @Inject constructor(
    private val submitRequisitionUseCase: SubmitRequisitionUseCase,
    private val searchEmployeesUseCase: SearchEmployeesUseCase,
    private val sessionExpirationHandler: SessionExpirationHandler,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewRequisitionUiState())
    val uiState: StateFlow<NewRequisitionUiState> = _uiState.asStateFlow()

    private val _events = Channel<NewRequisitionEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var employeeSearchJob: Job? = null

    fun switchFormType(type: RequisitionFormType) {
        _uiState.update {
            it.copy(
                formType = type,
                passengerForm = PassengerFormState(),
                logisticsForm = LogisticsFormState(),
                fieldErrors = emptyMap(),
                submitError = null
            )
        }
    }

    // --- Passenger form field updates ---

    fun onPassengerPickupDateTimeChange(value: LocalDateTime) =
        updatePassenger(FormField.PICKUP_DATE_TIME) { it.copy(pickupDateTime = value) }
    fun onPassengerPickupLocationChange(value: String) =
        updatePassenger(FormField.PICKUP_LOCATION) { it.copy(pickupLocation = value) }
    fun onPassengerDropLocationChange(value: String) =
        updatePassenger(FormField.DROP_LOCATION) { it.copy(dropLocation = value) }
    fun onUsedTypeChange(value: UsedType) = updatePassenger(field = null) { it.copy(usedType = value) }
    fun onPassengerCustomerNameChange(value: String) =
        updatePassenger(FormField.CUSTOMER_NAME) { it.copy(customerName = value) }
    fun onNumberOfPersonsChange(value: String) =
        updatePassenger(FormField.NUMBER_OF_PERSONS) { it.copy(numberOfPersons = value) }
    fun onRequiredForChange(value: RequiredFor) = updatePassenger(field = null) { it.copy(requiredFor = value) }
    fun onUserTypeChange(value: RequisitionUserType) = updatePassenger(field = null) { it.copy(userType = value) }
    fun onPurposeChange(value: String) = updatePassenger(FormField.PURPOSE) { it.copy(purpose = value) }
    fun onPassengerRemarksChange(value: String) = updatePassenger(field = null) { it.copy(remarks = value) }

    fun toggleEmployeeSelection(employee: Employee) = updatePassenger(FormField.EMPLOYEES) { form ->
        val current = form.selectedEmployees
        val updated = if (current.any { it.id == employee.id }) current.filterNot { it.id == employee.id } else current + employee
        form.copy(selectedEmployees = updated)
    }

    fun onEmployeeSearchQueryChange(query: String) {
        _uiState.update { it.copy(employeeSearchQuery = query) }
        employeeSearchJob?.cancel()
        employeeSearchJob = viewModelScope.launch {
            delay(EMPLOYEE_SEARCH_DEBOUNCE_MS)
            _uiState.update { it.copy(isSearchingEmployees = true) }
            when (val result = searchEmployeesUseCase(query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(employeeSearchResults = result.response, isSearchingEmployees = false)
                }
                is ApiResult.Logout -> {
                    sessionExpirationHandler.handle()
                    _uiState.update { it.copy(isSearchingEmployees = false) }
                    _events.send(NewRequisitionEvent.SessionExpired(result.message))
                }
                else -> _uiState.update { it.copy(isSearchingEmployees = false) }
            }
        }
    }

    // --- Logistics form field updates ---

    fun onLogisticsPickupDateTimeChange(value: LocalDateTime) =
        updateLogistics(FormField.PICKUP_DATE_TIME) { it.copy(pickupDateTime = value) }
    fun onLogisticsPickupLocationChange(value: String) =
        updateLogistics(FormField.PICKUP_LOCATION) { it.copy(pickupLocation = value) }
    fun onLogisticsDropLocationChange(value: String) =
        updateLogistics(FormField.DROP_LOCATION) { it.copy(dropLocation = value) }
    fun onVehicleTypeChange(value: VehicleType) = updateLogistics(field = null) { it.copy(vehicleType = value) }
    fun onLogisticsCustomerNameChange(value: String) =
        updateLogistics(FormField.CUSTOMER_NAME) { it.copy(customerName = value) }
    fun onUserDepartmentChange(value: String) =
        updateLogistics(FormField.USER_DEPARTMENT) { it.copy(userDepartment = value) }
    fun onLoadingCapacityChange(value: LoadingCapacity) = updateLogistics(field = null) { it.copy(loadingCapacity = value) }
    fun onGoodsWeightChange(value: String) = updateLogistics(FormField.GOODS_WEIGHT) { it.copy(goodsWeight = value) }
    fun onStoreNameChange(value: String) = updateLogistics(FormField.STORE_NAME) { it.copy(storeName = value) }
    fun onGoodsDetailsChange(value: String) = updateLogistics(FormField.GOODS_DETAILS) { it.copy(goodsDetails = value) }
    fun onLogisticsRemarksChange(value: String) = updateLogistics(field = null) { it.copy(remarks = value) }

    fun submit() {
        val state = _uiState.value
        val errors = if (state.formType == RequisitionFormType.PASSENGER) {
            validatePassenger(state.passengerForm)
        } else {
            validateLogistics(state.logisticsForm)
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val request = buildRequest(state)
        _uiState.update { it.copy(isSubmitting = true, submitError = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = submitRequisitionUseCase(request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(NewRequisitionEvent.Submitted)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, submitError = result.message ?: resourceProvider.getString(R.string.new_requisition_submit_failed))
                }
                is ApiResult.Offline -> _uiState.update { it.copy(isSubmitting = false, submitError = result.message) }
                is ApiResult.Maintenance -> _uiState.update { it.copy(isSubmitting = false, submitError = result.message) }
                is ApiResult.Logout -> {
                    sessionExpirationHandler.handle()
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(NewRequisitionEvent.SessionExpired(result.message))
                }
            }
        }
    }

    private fun buildRequest(state: NewRequisitionUiState): NewRequisitionRequest {
        return if (state.formType == RequisitionFormType.PASSENGER) {
            val form = state.passengerForm
            NewRequisitionRequest.Passenger(
                pickupDateTime = form.pickupDateTime!!,
                pickupLocation = form.pickupLocation,
                dropLocation = form.dropLocation,
                remarks = form.remarks.ifBlank { null },
                usedType = form.usedType,
                customerName = form.customerName,
                numberOfPersons = form.numberOfPersons.toIntOrNull() ?: 1,
                requiredFor = form.requiredFor,
                userType = if (form.requiredFor == RequiredFor.SOMEONE_ELSE) form.userType else null,
                employeeIds = if (form.requiredFor == RequiredFor.SOMEONE_ELSE) form.selectedEmployees.map { it.id } else emptyList(),
                purpose = form.purpose
            )
        } else {
            val form = state.logisticsForm
            NewRequisitionRequest.Logistics(
                pickupDateTime = form.pickupDateTime!!,
                pickupLocation = form.pickupLocation,
                dropLocation = form.dropLocation,
                remarks = form.remarks.ifBlank { null },
                vehicleType = form.vehicleType,
                customerName = form.customerName,
                userDepartment = form.userDepartment,
                loadingCapacity = form.loadingCapacity,
                goodsWeight = form.goodsWeight,
                storeName = form.storeName,
                goodsDetails = form.goodsDetails
            )
        }
    }

    private fun validatePassenger(form: PassengerFormState): Map<String, String> {
        val required = resourceProvider.getString(R.string.new_requisition_error_required)
        val errors = mutableMapOf<String, String>()
        if (form.pickupDateTime == null) errors[FormField.PICKUP_DATE_TIME] = required
        if (form.pickupLocation.isBlank()) errors[FormField.PICKUP_LOCATION] = required
        if (form.dropLocation.isBlank()) errors[FormField.DROP_LOCATION] = required
        if (form.customerName.isBlank()) errors[FormField.CUSTOMER_NAME] = required
        val persons = form.numberOfPersons.toIntOrNull()
        if (persons == null || persons <= 0) {
            errors[FormField.NUMBER_OF_PERSONS] = resourceProvider.getString(R.string.new_requisition_error_number_invalid)
        }
        if (form.purpose.isBlank()) errors[FormField.PURPOSE] = required
        if (form.requiredFor == RequiredFor.SOMEONE_ELSE && form.selectedEmployees.isEmpty()) {
            errors[FormField.EMPLOYEES] = resourceProvider.getString(R.string.new_requisition_error_select_employee)
        }
        return errors
    }

    private fun validateLogistics(form: LogisticsFormState): Map<String, String> {
        val required = resourceProvider.getString(R.string.new_requisition_error_required)
        val errors = mutableMapOf<String, String>()
        if (form.pickupDateTime == null) errors[FormField.PICKUP_DATE_TIME] = required
        if (form.pickupLocation.isBlank()) errors[FormField.PICKUP_LOCATION] = required
        if (form.dropLocation.isBlank()) errors[FormField.DROP_LOCATION] = required
        if (form.customerName.isBlank()) errors[FormField.CUSTOMER_NAME] = required
        if (form.userDepartment.isBlank()) errors[FormField.USER_DEPARTMENT] = required
        if (form.goodsWeight.isBlank()) errors[FormField.GOODS_WEIGHT] = required
        if (form.storeName.isBlank()) errors[FormField.STORE_NAME] = required
        if (form.goodsDetails.isBlank()) errors[FormField.GOODS_DETAILS] = required
        return errors
    }

    private inline fun updatePassenger(field: String?, transform: (PassengerFormState) -> PassengerFormState) {
        _uiState.update {
            it.copy(
                passengerForm = transform(it.passengerForm),
                fieldErrors = if (field != null) it.fieldErrors - field else it.fieldErrors
            )
        }
    }

    private inline fun updateLogistics(field: String?, transform: (LogisticsFormState) -> LogisticsFormState) {
        _uiState.update {
            it.copy(
                logisticsForm = transform(it.logisticsForm),
                fieldErrors = if (field != null) it.fieldErrors - field else it.fieldErrors
            )
        }
    }
}
