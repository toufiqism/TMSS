package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.model.RequisitionListFilter
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import javax.inject.Inject

class GetRequisitionsUseCase @Inject constructor(
    private val repository: RequisitionRepository
) {
    suspend operator fun invoke(filter: RequisitionListFilter): ApiResult<List<Requisition>> =
        repository.getRequisitions(filter)
}
