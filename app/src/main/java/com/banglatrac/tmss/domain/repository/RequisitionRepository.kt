package com.banglatrac.tmss.domain.repository

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.NewRequisitionRequest
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionListFilter

interface RequisitionRepository {
    suspend fun getDashboardSummary(): ApiResult<DashboardSummary>
    suspend fun getRequisitions(filter: RequisitionListFilter): ApiResult<List<Requisition>>
    suspend fun submitRequisition(request: NewRequisitionRequest): ApiResult<Requisition>
    suspend fun cancelRequisition(id: String): ApiResult<Unit>
    suspend fun searchEmployees(query: String): ApiResult<List<Employee>>
}
