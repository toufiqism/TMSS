package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.NewRequisitionRequest
import com.banglatrac.tmss.domain.model.Requisition
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import javax.inject.Inject

class SubmitRequisitionUseCase @Inject constructor(
    private val repository: RequisitionRepository
) {
    suspend operator fun invoke(request: NewRequisitionRequest): ApiResult<Requisition> =
        repository.submitRequisition(request)
}
