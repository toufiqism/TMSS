package com.banglatrac.tmss.testing

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.NewRequisitionRequest
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionListFilter
import com.banglatrac.tmss.domain.repository.RequisitionRepository

class TestRequisitionRepository(
    private var dashboardSummaryResult: ApiResult<DashboardSummary> = ApiResult.Success(sampleDashboardSummary()),
    private var getRequisitionsResult: ApiResult<List<Requisition>> = ApiResult.Success(emptyList()),
    private var submitHandler: (NewRequisitionRequest) -> ApiResult<Requisition> = {
        ApiResult.Error("not stubbed")
    },
    private var cancelResult: ApiResult<Unit> = ApiResult.Success(Unit),
    private var searchEmployeesResult: ApiResult<List<Employee>> = ApiResult.Success(emptyList())
) : RequisitionRepository {

    var lastFilter: RequisitionListFilter? = null
        private set
    var lastSubmittedRequest: NewRequisitionRequest? = null
        private set
    var lastCancelId: String? = null
        private set
    var lastSearchQuery: String? = null
        private set

    fun setDashboardSummaryResult(result: ApiResult<DashboardSummary>) {
        dashboardSummaryResult = result
    }

    fun setGetRequisitionsResult(result: ApiResult<List<Requisition>>) {
        getRequisitionsResult = result
    }

    fun setSubmitHandler(handler: (NewRequisitionRequest) -> ApiResult<Requisition>) {
        submitHandler = handler
    }

    fun setCancelResult(result: ApiResult<Unit>) {
        cancelResult = result
    }

    override suspend fun getDashboardSummary(): ApiResult<DashboardSummary> = dashboardSummaryResult

    override suspend fun getRequisitions(filter: RequisitionListFilter): ApiResult<List<Requisition>> {
        lastFilter = filter
        return getRequisitionsResult
    }

    override suspend fun submitRequisition(request: NewRequisitionRequest): ApiResult<Requisition> {
        lastSubmittedRequest = request
        return submitHandler(request)
    }

    override suspend fun cancelRequisition(id: String): ApiResult<Unit> {
        lastCancelId = id
        return cancelResult
    }

    override suspend fun searchEmployees(query: String): ApiResult<List<Employee>> {
        lastSearchQuery = query
        return searchEmployeesResult
    }
}
