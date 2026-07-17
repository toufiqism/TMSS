package com.banglatrac.tmss.domain.usecase

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.repository.RequisitionRepository
import javax.inject.Inject

class SearchEmployeesUseCase @Inject constructor(
    private val repository: RequisitionRepository
) {
    suspend operator fun invoke(query: String): ApiResult<List<Employee>> =
        repository.searchEmployees(query)
}
