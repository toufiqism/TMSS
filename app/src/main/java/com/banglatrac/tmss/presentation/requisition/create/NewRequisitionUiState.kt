package com.banglatrac.tmss.presentation.requisition.create

import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.LoadingCapacity
import com.banglatrac.tmss.domain.model.RequiredFor
import com.banglatrac.tmss.domain.model.RequisitionUserType
import com.banglatrac.tmss.domain.model.UsedType
import com.banglatrac.tmss.domain.model.VehicleType
import java.time.LocalDateTime

enum class RequisitionFormType { PASSENGER, LOGISTICS }

data class PassengerFormState(
    val pickupDateTime: LocalDateTime? = null,
    val pickupLocation: String = "",
    val dropLocation: String = "",
    val usedType: UsedType = UsedType.PICKUP,
    val customerName: String = "",
    val numberOfPersons: String = "",
    val requiredFor: RequiredFor = RequiredFor.OWN_USER,
    val userType: RequisitionUserType = RequisitionUserType.INTERNAL,
    val selectedEmployees: List<Employee> = emptyList(),
    val purpose: String = "",
    val remarks: String = ""
)

data class LogisticsFormState(
    val pickupDateTime: LocalDateTime? = null,
    val pickupLocation: String = "",
    val dropLocation: String = "",
    val vehicleType: VehicleType = VehicleType.COVER_VAN,
    val customerName: String = "",
    val userDepartment: String = "",
    val loadingCapacity: LoadingCapacity = LoadingCapacity.TON_1_5,
    val goodsWeight: String = "",
    val storeName: String = "",
    val goodsDetails: String = "",
    val remarks: String = ""
)

data class NewRequisitionUiState(
    val formType: RequisitionFormType = RequisitionFormType.PASSENGER,
    val passengerForm: PassengerFormState = PassengerFormState(),
    val logisticsForm: LogisticsFormState = LogisticsFormState(),
    val employeeSearchQuery: String = "",
    val employeeSearchResults: List<Employee> = emptyList(),
    val isSearchingEmployees: Boolean = false,
    val isSubmitting: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val submitError: String? = null
)

sealed interface NewRequisitionEvent {
    data object Submitted : NewRequisitionEvent
    data class SessionExpired(val message: String) : NewRequisitionEvent
}

internal object FormField {
    const val PICKUP_DATE_TIME = "pickupDateTime"
    const val PICKUP_LOCATION = "pickupLocation"
    const val DROP_LOCATION = "dropLocation"
    const val CUSTOMER_NAME = "customerName"
    const val NUMBER_OF_PERSONS = "numberOfPersons"
    const val PURPOSE = "purpose"
    const val EMPLOYEES = "employees"
    const val USER_DEPARTMENT = "userDepartment"
    const val GOODS_WEIGHT = "goodsWeight"
    const val STORE_NAME = "storeName"
    const val GOODS_DETAILS = "goodsDetails"
}
