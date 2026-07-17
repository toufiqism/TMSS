package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.DashboardSummary
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import javax.inject.Inject

class GetDashboardSummaryUseCase @Inject constructor(
    private val repository: RequisitionRepository
) {
    suspend operator fun invoke(): ApiResult<DashboardSummary> = repository.getDashboardSummary()
}
