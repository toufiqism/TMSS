package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import javax.inject.Inject

class CancelRequisitionUseCase @Inject constructor(
    private val repository: RequisitionRepository
) {
    suspend operator fun invoke(id: String): ApiResult<Unit> = repository.cancelRequisition(id)
}
