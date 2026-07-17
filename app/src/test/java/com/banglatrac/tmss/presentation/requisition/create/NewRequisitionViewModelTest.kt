package com.banglatrac.tmss.presentation.requisition.create

import com.banglatrac.tmss.core.ApiResult
import com.banglatrac.tmss.core.SessionExpirationHandler
import com.banglatrac.tmss.domain.model.Employee
import com.banglatrac.tmss.domain.model.NewRequisitionRequest
import com.banglatrac.tmss.domain.model.RequiredFor
import com.banglatrac.tmss.domain.usecase.SearchEmployeesUseCase
import com.banglatrac.tmss.domain.usecase.SubmitRequisitionUseCase
import com.banglatrac.tmss.testing.TestAuthRepository
import com.banglatrac.tmss.testing.TestRequisitionRepository
import com.banglatrac.tmss.testing.sampleRequisition
import com.banglatrac.tmss.utils.FakeResourceProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class NewRequisitionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        requisitionRepository: TestRequisitionRepository = TestRequisitionRepository(),
        authRepository: TestAuthRepository = TestAuthRepository()
    ) = NewRequisitionViewModel(
        submitRequisitionUseCase = SubmitRequisitionUseCase(requisitionRepository),
        searchEmployeesUseCase = SearchEmployeesUseCase(requisitionRepository),
        sessionExpirationHandler = SessionExpirationHandler(authRepository),
        resourceProvider = FakeResourceProvider()
    )

    private fun fillValidPassengerForm(viewModel: NewRequisitionViewModel) {
        viewModel.onPassengerPickupDateTimeChange(LocalDateTime.of(2026, 7, 20, 9, 0))
        viewModel.onPassengerPickupLocationChange("Head Office")
        viewModel.onPassengerDropLocationChange("Airport")
        viewModel.onPassengerCustomerNameChange("Md. Tofiq Akbar")
        viewModel.onNumberOfPersonsChange("2")
        viewModel.onPurposeChange("Client meeting")
    }

    @Test
    fun `submit with empty passenger form blocks and reports every required field`() = runTest {
        val repo = TestRequisitionRepository()
        val viewModel = createViewModel(repo)

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        val errors = viewModel.uiState.value.fieldErrors
        assertTrue(errors.containsKey(FormField.PICKUP_DATE_TIME))
        assertTrue(errors.containsKey(FormField.PICKUP_LOCATION))
        assertTrue(errors.containsKey(FormField.DROP_LOCATION))
        assertTrue(errors.containsKey(FormField.CUSTOMER_NAME))
        assertTrue(errors.containsKey(FormField.NUMBER_OF_PERSONS))
        assertTrue(errors.containsKey(FormField.PURPOSE))
        assertNull(repo.lastSubmittedRequest)
    }

    @Test
    fun `submit with valid passenger form succeeds and emits Submitted`() = runTest {
        val repo = TestRequisitionRepository(submitHandler = { request ->
            ApiResult.Success(sampleRequisition(id = "new1"))
        })
        val viewModel = createViewModel(repo)
        fillValidPassengerForm(viewModel)

        viewModel.submit()
        assertTrue(viewModel.uiState.value.isSubmitting)
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSubmitting)
        assertEquals(NewRequisitionEvent.Submitted, viewModel.events.first())
        assertTrue(repo.lastSubmittedRequest is NewRequisitionRequest.Passenger)
    }

    @Test
    fun `zero or non-numeric persons is rejected`() = runTest {
        val repo = TestRequisitionRepository()
        val viewModel = createViewModel(repo)
        fillValidPassengerForm(viewModel)
        viewModel.onNumberOfPersonsChange("0")

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.fieldErrors.containsKey(FormField.NUMBER_OF_PERSONS))
        assertNull(repo.lastSubmittedRequest)
    }

    @Test
    fun `requiredFor SomeoneElse without selected employees is rejected`() = runTest {
        val repo = TestRequisitionRepository()
        val viewModel = createViewModel(repo)
        fillValidPassengerForm(viewModel)
        viewModel.onRequiredForChange(RequiredFor.SOMEONE_ELSE)

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.fieldErrors.containsKey(FormField.EMPLOYEES))
        assertNull(repo.lastSubmittedRequest)
    }

    @Test
    fun `selecting an employee clears the employees field error`() = runTest {
        val repo = TestRequisitionRepository()
        val viewModel = createViewModel(repo)
        fillValidPassengerForm(viewModel)
        viewModel.onRequiredForChange(RequiredFor.SOMEONE_ELSE)
        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.fieldErrors.containsKey(FormField.EMPLOYEES))

        viewModel.toggleEmployeeSelection(Employee("e1", "Rafiq Hasan", "1-101", "Manager", "Ops", "B-Trac"))

        assertFalse(viewModel.uiState.value.fieldErrors.containsKey(FormField.EMPLOYEES))
        assertEquals(1, viewModel.uiState.value.passengerForm.selectedEmployees.size)
    }

    @Test
    fun `editing one field only clears that field's error, others remain`() = runTest {
        val repo = TestRequisitionRepository()
        val viewModel = createViewModel(repo)
        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.fieldErrors.containsKey(FormField.CUSTOMER_NAME))
        assertTrue(viewModel.uiState.value.fieldErrors.containsKey(FormField.PURPOSE))

        viewModel.onPassengerCustomerNameChange("Md. Tofiq Akbar")

        assertFalse(viewModel.uiState.value.fieldErrors.containsKey(FormField.CUSTOMER_NAME))
        assertTrue(viewModel.uiState.value.fieldErrors.containsKey(FormField.PURPOSE))
    }

    @Test
    fun `switching form type resets both forms`() = runTest {
        val repo = TestRequisitionRepository()
        val viewModel = createViewModel(repo)
        fillValidPassengerForm(viewModel)

        viewModel.switchFormType(RequisitionFormType.LOGISTICS)
        viewModel.switchFormType(RequisitionFormType.PASSENGER)

        assertEquals(PassengerFormState(), viewModel.uiState.value.passengerForm)
    }

    @Test
    fun `employee search debounces and populates results`() = runTest {
        val employees = listOf(Employee("e1", "Rafiq Hasan", "1-101", "Manager", "Ops", "B-Trac"))
        val repo = TestRequisitionRepository(searchEmployeesResult = ApiResult.Success(employees))
        val viewModel = createViewModel(repo)

        viewModel.onEmployeeSearchQueryChange("Ra")
        viewModel.onEmployeeSearchQueryChange("Rafiq")
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Rafiq", repo.lastSearchQuery)
        assertEquals(employees, viewModel.uiState.value.employeeSearchResults)
    }

    @Test
    fun `submit failure surfaces submitError and keeps form data`() = runTest {
        val repo = TestRequisitionRepository(submitHandler = { ApiResult.Error("Server error") })
        val viewModel = createViewModel(repo)
        fillValidPassengerForm(viewModel)

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Server error", viewModel.uiState.value.submitError)
        assertEquals("Md. Tofiq Akbar", viewModel.uiState.value.passengerForm.customerName)
    }

    @Test
    fun `submit session expiry clears session and emits event`() = runTest {
        val repo = TestRequisitionRepository(submitHandler = { ApiResult.Logout("Session expired", 401) })
        val authRepo = TestAuthRepository()
        val viewModel = createViewModel(repo, authRepo)
        fillValidPassengerForm(viewModel)

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(authRepo.logoutCalled)
        assertEquals(NewRequisitionEvent.SessionExpired("Session expired"), viewModel.events.first())
    }

    @Test
    fun `valid logistics form builds a Logistics request`() = runTest {
        val repo = TestRequisitionRepository(submitHandler = { ApiResult.Success(sampleRequisition(id = "new2")) })
        val viewModel = createViewModel(repo)
        viewModel.switchFormType(RequisitionFormType.LOGISTICS)
        viewModel.onLogisticsPickupDateTimeChange(LocalDateTime.of(2026, 7, 20, 9, 0))
        viewModel.onLogisticsCustomerNameChange("Md. Tofiq Akbar")
        viewModel.onUserDepartmentChange("Operations")
        viewModel.onGoodsWeightChange("2 Ton")
        viewModel.onLogisticsPickupLocationChange("Warehouse")
        viewModel.onLogisticsDropLocationChange("Depot")
        viewModel.onStoreNameChange("Central Store")
        viewModel.onGoodsDetailsChange("Spare parts")

        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(repo.lastSubmittedRequest is NewRequisitionRequest.Logistics)
        assertEquals(NewRequisitionEvent.Submitted, viewModel.events.first())
    }
}
