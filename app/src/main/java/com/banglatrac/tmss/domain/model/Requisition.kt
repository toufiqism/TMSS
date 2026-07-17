package com.banglatrac.tmss.domain.model

import java.time.LocalDateTime

enum class RequisitionStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    ASSIGNED("Assigned"),
    REJECTED("Rejected")
}

enum class RequisitionType {
    PASSENGER,
    LOGISTICS
}

enum class UsedType(val label: String) {
    PICKUP("Pickup"),
    DROP("Drop"),
    PICKUP_AND_DROP("Pickup & Drop")
}

enum class RequiredFor(val label: String) {
    OWN_USER("Own User"),
    SOMEONE_ELSE("Someone Else")
}

enum class RequisitionUserType(val label: String) {
    INTERNAL("Internal User"),
    EXTERNAL("External User")
}

enum class VehicleType(val label: String) {
    COVER_VAN("Cover Van"),
    OPEN_TRUCK("Open Truck")
}

enum class LoadingCapacity(val label: String) {
    TON_1_5("1-5 Ton"),
    TON_2("2 Ton"),
    TON_3("3 Ton"),
    TON_5("5 Ton"),
    TON_7("7 Ton")
}

sealed interface RequisitionDetails {
    data class Passenger(
        val usedType: UsedType,
        val customerName: String,
        val numberOfPersons: Int,
        val requiredFor: RequiredFor,
        val userType: RequisitionUserType?,
        val employeeIds: List<String>,
        val purpose: String
    ) : RequisitionDetails

    data class Logistics(
        val vehicleType: VehicleType,
        val customerName: String,
        val userDepartment: String,
        val loadingCapacity: LoadingCapacity,
        val goodsWeight: String,
        val storeName: String,
        val goodsDetails: String
    ) : RequisitionDetails
}

data class Requisition(
    val id: String,
    val pickupDateTime: LocalDateTime,
    val pickupLocation: String,
    val dropLocation: String,
    val remarks: String?,
    val status: RequisitionStatus,
    val details: RequisitionDetails,
    val createdAt: LocalDateTime
) {
    val type: RequisitionType
        get() = when (details) {
            is RequisitionDetails.Passenger -> RequisitionType.PASSENGER
            is RequisitionDetails.Logistics -> RequisitionType.LOGISTICS
        }
}

sealed interface NewRequisitionRequest {
    val pickupDateTime: LocalDateTime
    val pickupLocation: String
    val dropLocation: String
    val remarks: String?

    data class Passenger(
        override val pickupDateTime: LocalDateTime,
        override val pickupLocation: String,
        override val dropLocation: String,
        override val remarks: String?,
        val usedType: UsedType,
        val customerName: String,
        val numberOfPersons: Int,
        val requiredFor: RequiredFor,
        val userType: RequisitionUserType?,
        val employeeIds: List<String>,
        val purpose: String
    ) : NewRequisitionRequest

    data class Logistics(
        override val pickupDateTime: LocalDateTime,
        override val pickupLocation: String,
        override val dropLocation: String,
        override val remarks: String?,
        val vehicleType: VehicleType,
        val customerName: String,
        val userDepartment: String,
        val loadingCapacity: LoadingCapacity,
        val goodsWeight: String,
        val storeName: String,
        val goodsDetails: String
    ) : NewRequisitionRequest
}

data class DashboardSummary(
    val allCount: Int,
    val approvedCount: Int,
    val assignedCount: Int,
    val pendingCount: Int,
    val rejectedCount: Int,
    val recentRequisitions: List<Requisition>
)

enum class RequisitionSortField {
    DATE, PICKUP, DESTINATION, PURPOSE, STATUS
}

data class RequisitionListFilter(
    val startDate: LocalDateTime? = null,
    val endDate: LocalDateTime? = null,
    val searchQuery: String = "",
    val page: Int = 1,
    val pageSize: Int = 10,
    val sortBy: RequisitionSortField = RequisitionSortField.DATE,
    val sortDescending: Boolean = true
)
