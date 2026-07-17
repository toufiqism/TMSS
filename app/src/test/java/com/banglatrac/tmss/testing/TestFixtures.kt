package com.banglatrac.tmss.testing

import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.model.RequiredFor
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionDetails
import com.banglatrac.tmss.domain.model.RequisitionStatus
import com.banglatrac.tmss.domain.model.UsedType
import java.time.LocalDateTime

fun sampleRequisition(
    id: String = "r1",
    status: RequisitionStatus = RequisitionStatus.PENDING,
    pickupDateTime: LocalDateTime = LocalDateTime.of(2026, 7, 17, 9, 0)
) = Requisition(
    id = id,
    pickupDateTime = pickupDateTime,
    pickupLocation = "Head Office, Tejgaon, Dhaka",
    dropLocation = "Hazrat Shahjalal International Airport",
    remarks = null,
    status = status,
    details = RequisitionDetails.Passenger(
        usedType = UsedType.PICKUP_AND_DROP,
        customerName = "Md. Tofiq Akbar",
        numberOfPersons = 1,
        requiredFor = RequiredFor.OWN_USER,
        userType = null,
        employeeIds = emptyList(),
        purpose = "Client meeting"
    ),
    createdAt = pickupDateTime.minusHours(1)
)

fun sampleDashboardSummary(recent: List<Requisition> = listOf(sampleRequisition())) = DashboardSummary(
    allCount = 5,
    approvedCount = 2,
    assignedCount = 1,
    pendingCount = 1,
    rejectedCount = 1,
    recentRequisitions = recent
)
