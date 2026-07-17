package com.banglatrac.tmss.data.repository

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.LoadingCapacity
import com.banglatrac.tmss.domain.model.NewRequisitionRequest
import com.banglatrac.tmss.domain.model.RequiredFor
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionDetails
import com.banglatrac.tmss.domain.model.RequisitionListFilter
import com.banglatrac.tmss.domain.model.RequisitionSortField
import com.banglatrac.tmss.domain.model.RequisitionStatus
import com.banglatrac.tmss.domain.model.RequisitionUserType
import com.banglatrac.tmss.domain.model.UsedType
import com.banglatrac.tmss.domain.model.VehicleType
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory stand-in for the real backend (see FakeAuthRepository for why). Employee names here
 * are synthetic, not the real company directory pulled up while inspecting the web app's
 * "Select Employees" picker — that was real personnel data and doesn't belong hardcoded into
 * app source.
 */
@Singleton
class FakeRequisitionRepository @Inject constructor() : RequisitionRepository {

    private val mutex = Mutex()
    private val now = LocalDateTime.now()

    private val employees = listOf(
        Employee("e1", "Rafiq Hasan", "1-101", "Deputy Manager", "Operations", "Bangla Trac Communications Ltd."),
        Employee("e2", "Nusrat Jahan", "1-102", "Assistant Manager", "Finance & Accounts", "Bangla Trac Communications Ltd."),
        Employee("e3", "Shahriar Kabir", "1-103", "Senior Executive", "Administration", "B-Trac Solutions Limited"),
        Employee("e4", "Farhana Islam", "1-104", "Manager", "Human Resources", "Bangla Trac Communications Ltd."),
        Employee("e5", "Imran Chowdhury", "1-105", "Executive", "Core Network", "B-Trac Solutions Limited"),
        Employee("e6", "Sabbir Ahmed", "1-106", "Senior Manager", "Corporate Affairs", "Bangla Trac Communications Ltd.")
    )

    private val requisitions = mutableListOf(
        Requisition(
            id = "r1",
            pickupDateTime = now.minusDays(1).withHour(9).withMinute(0),
            pickupLocation = "Head Office, Tejgaon, Dhaka",
            dropLocation = "Hazrat Shahjalal International Airport",
            remarks = null,
            status = RequisitionStatus.APPROVED,
            details = RequisitionDetails.Passenger(
                usedType = UsedType.PICKUP_AND_DROP,
                customerName = "Md. Tofiq Akbar",
                numberOfPersons = 1,
                requiredFor = RequiredFor.OWN_USER,
                userType = null,
                employeeIds = emptyList(),
                purpose = "Client meeting airport pickup"
            ),
            createdAt = now.minusDays(1).withHour(8).withMinute(10)
        ),
        Requisition(
            id = "r2",
            pickupDateTime = now.minusHours(6),
            pickupLocation = "Gulshan-1, Dhaka",
            dropLocation = "Head Office, Tejgaon, Dhaka",
            remarks = "Please confirm 30 minutes before pickup",
            status = RequisitionStatus.PENDING,
            details = RequisitionDetails.Passenger(
                usedType = UsedType.PICKUP,
                customerName = "Md. Tofiq Akbar",
                numberOfPersons = 3,
                requiredFor = RequiredFor.SOMEONE_ELSE,
                userType = RequisitionUserType.INTERNAL,
                employeeIds = listOf("e1", "e4"),
                purpose = "Vendor negotiation meeting"
            ),
            createdAt = now.minusHours(7)
        ),
        Requisition(
            id = "r3",
            pickupDateTime = now.minusDays(3).withHour(14).withMinute(30),
            pickupLocation = "Central Warehouse, Tongi",
            dropLocation = "Chattogram Depot",
            remarks = null,
            status = RequisitionStatus.ASSIGNED,
            details = RequisitionDetails.Logistics(
                vehicleType = VehicleType.OPEN_TRUCK,
                customerName = "Md. Tofiq Akbar",
                userDepartment = "Operations",
                loadingCapacity = LoadingCapacity.TON_5,
                goodsWeight = "4.2 Ton",
                storeName = "Central Warehouse",
                goodsDetails = "Network equipment pallets (12 boxes)"
            ),
            createdAt = now.minusDays(3).withHour(11).withMinute(0)
        ),
        Requisition(
            id = "r4",
            pickupDateTime = now.minusDays(5).withHour(10).withMinute(0),
            pickupLocation = "Uttara Sector 7, Dhaka",
            dropLocation = "Head Office, Tejgaon, Dhaka",
            remarks = "Requested on short notice",
            status = RequisitionStatus.REJECTED,
            details = RequisitionDetails.Passenger(
                usedType = UsedType.DROP,
                customerName = "Md. Tofiq Akbar",
                numberOfPersons = 1,
                requiredFor = RequiredFor.OWN_USER,
                userType = null,
                employeeIds = emptyList(),
                purpose = "Personal errand"
            ),
            createdAt = now.minusDays(5).withHour(9).withMinute(45)
        ),
        Requisition(
            id = "r5",
            pickupDateTime = now.minusDays(8).withHour(8).withMinute(30),
            pickupLocation = "Head Office, Tejgaon, Dhaka",
            dropLocation = "Savar Plant",
            remarks = null,
            status = RequisitionStatus.APPROVED,
            details = RequisitionDetails.Logistics(
                vehicleType = VehicleType.COVER_VAN,
                customerName = "Md. Tofiq Akbar",
                userDepartment = "Operations",
                loadingCapacity = LoadingCapacity.TON_2,
                goodsWeight = "1.8 Ton",
                storeName = "Head Office Stores",
                goodsDetails = "Spare parts for Savar plant maintenance"
            ),
            createdAt = now.minusDays(8).withHour(8).withMinute(0)
        )
    )

    override suspend fun getDashboardSummary(): ApiResult<DashboardSummary> = mutex.withLock {
        delay(400)
        ApiResult.Success(
            DashboardSummary(
                allCount = requisitions.size,
                approvedCount = requisitions.count { it.status == RequisitionStatus.APPROVED },
                assignedCount = requisitions.count { it.status == RequisitionStatus.ASSIGNED },
                pendingCount = requisitions.count { it.status == RequisitionStatus.PENDING },
                rejectedCount = requisitions.count { it.status == RequisitionStatus.REJECTED },
                recentRequisitions = requisitions.sortedByDescending { it.createdAt }.take(5)
            )
        )
    }

    override suspend fun getRequisitions(filter: RequisitionListFilter): ApiResult<List<Requisition>> =
        mutex.withLock {
            delay(500)
            var result = requisitions.toList()

            if (filter.searchQuery.isNotBlank()) {
                val q = filter.searchQuery.trim().lowercase()
                result = result.filter {
                    it.pickupLocation.lowercase().contains(q) ||
                        it.dropLocation.lowercase().contains(q) ||
                        it.purposeText().lowercase().contains(q)
                }
            }
            filter.startDate?.let { start -> result = result.filter { !it.pickupDateTime.isBefore(start) } }
            filter.endDate?.let { end -> result = result.filter { !it.pickupDateTime.isAfter(end) } }

            val comparator = when (filter.sortBy) {
                RequisitionSortField.DATE -> compareBy<Requisition> { it.pickupDateTime }
                RequisitionSortField.PICKUP -> compareBy { it.pickupLocation }
                RequisitionSortField.DESTINATION -> compareBy { it.dropLocation }
                RequisitionSortField.PURPOSE -> compareBy { it.purposeText() }
                RequisitionSortField.STATUS -> compareBy { it.status.ordinal }
            }
            result = if (filter.sortDescending) result.sortedWith(comparator.reversed()) else result.sortedWith(comparator)

            val fromIndex = ((filter.page - 1) * filter.pageSize).coerceAtLeast(0)
            val page = if (fromIndex >= result.size) {
                emptyList()
            } else {
                result.subList(fromIndex, minOf(fromIndex + filter.pageSize, result.size))
            }
            ApiResult.Success(page)
        }

    override suspend fun submitRequisition(request: NewRequisitionRequest): ApiResult<Requisition> =
        mutex.withLock {
            delay(700)
            val details = when (request) {
                is NewRequisitionRequest.Passenger -> RequisitionDetails.Passenger(
                    usedType = request.usedType,
                    customerName = request.customerName,
                    numberOfPersons = request.numberOfPersons,
                    requiredFor = request.requiredFor,
                    userType = request.userType,
                    employeeIds = request.employeeIds,
                    purpose = request.purpose
                )
                is NewRequisitionRequest.Logistics -> RequisitionDetails.Logistics(
                    vehicleType = request.vehicleType,
                    customerName = request.customerName,
                    userDepartment = request.userDepartment,
                    loadingCapacity = request.loadingCapacity,
                    goodsWeight = request.goodsWeight,
                    storeName = request.storeName,
                    goodsDetails = request.goodsDetails
                )
            }
            val created = Requisition(
                id = UUID.randomUUID().toString(),
                pickupDateTime = request.pickupDateTime,
                pickupLocation = request.pickupLocation,
                dropLocation = request.dropLocation,
                remarks = request.remarks,
                status = RequisitionStatus.PENDING,
                details = details,
                createdAt = LocalDateTime.now()
            )
            requisitions.add(0, created)
            ApiResult.Success(created)
        }

    override suspend fun cancelRequisition(id: String): ApiResult<Unit> = mutex.withLock {
        delay(300)
        val target = requisitions.find { it.id == id }
            ?: return@withLock ApiResult.Error("Requisition not found")
        if (target.status != RequisitionStatus.PENDING) {
            return@withLock ApiResult.Error("Only pending requisitions can be cancelled")
        }
        requisitions.remove(target)
        ApiResult.Success(Unit)
    }

    override suspend fun searchEmployees(query: String): ApiResult<List<Employee>> {
        delay(300)
        val matches = if (query.isBlank()) {
            employees
        } else {
            employees.filter { it.name.contains(query, ignoreCase = true) }
        }
        return ApiResult.Success(matches.take(10))
    }

    private fun Requisition.purposeText(): String = when (val d = details) {
        is RequisitionDetails.Passenger -> d.purpose
        is RequisitionDetails.Logistics -> d.goodsDetails
    }
}
