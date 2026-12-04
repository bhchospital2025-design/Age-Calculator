package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.AgeCalculationOutcome
import com.example.domain.AgeCalculator
import com.example.domain.CalendarSystem
import com.example.domain.SimpleDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AgeCalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AgeCalculatorUiState())
    val uiState: StateFlow<AgeCalculatorUiState> = _uiState.asStateFlow()

    fun onCalendarSystemChanged(newSystem: CalendarSystem) {
        val current = _uiState.value
        if (current.calendarSystem == newSystem) return

        val convertedTarget = if (current.isCustomTargetDate) {
            convertDate(current.targetDate, from = current.calendarSystem, to = newSystem)
                ?: SimpleDate.today(newSystem)
        } else {
            SimpleDate.today(newSystem)
        }

        val y = current.birthYearInput.toIntOrNull()
        val m = current.birthMonthInput.toIntOrNull()
        val d = current.birthDayInput.toIntOrNull()
        val convertedBirth = if (y != null && m != null && d != null &&
            AgeCalculator.isValidDate(current.calendarSystem, y, m, d)
        ) {
            convertDate(SimpleDate(y, m, d), from = current.calendarSystem, to = newSystem)
        } else {
            null
        }

        _uiState.update { state ->
            state.copy(
                calendarSystem = newSystem,
                birthYearInput = convertedBirth?.year?.toString() ?: "",
                birthMonthInput = convertedBirth?.month?.toString()?.padStart(2, '0') ?: "",
                birthDayInput = convertedBirth?.day?.toString()?.padStart(2, '0') ?: "",
                targetDate = convertedTarget,
                isCustomTargetDate = convertedTarget != SimpleDate.today(newSystem),
                calculationResult = null,
                validationError = null
            )
        }

        if (convertedBirth != null) {
            calculateAge()
        }
    }

    private fun convertDate(date: SimpleDate, from: CalendarSystem, to: CalendarSystem): SimpleDate? {
        if (from == to) return date
        return when (from to to) {
            CalendarSystem.BS to CalendarSystem.AD -> SimpleDate.toAdFromBs(date)
            CalendarSystem.AD to CalendarSystem.BS -> SimpleDate.toBsFromAd(date)
            else -> date
        }
    }

    fun onBirthYearChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(4)
        _uiState.update {
            it.copy(
                birthYearInput = digitsOnly,
                validationError = null
            )
        }
    }

    fun onBirthMonthChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(2)
        _uiState.update {
            it.copy(
                birthMonthInput = digitsOnly,
                validationError = null
            )
        }
    }

    fun onBirthMonthSelected(month: Int) {
        _uiState.update {
            it.copy(
                birthMonthInput = month.toString().padStart(2, '0'),
                validationError = null
            )
        }
    }

    fun onBirthDayChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(2)
        _uiState.update {
            it.copy(
                birthDayInput = digitsOnly,
                validationError = null
            )
        }
    }

    fun onBirthDatePickedFromCalendar(date: SimpleDate) {
        _uiState.update { state ->
            state.copy(
                birthYearInput = date.year.toString(),
                birthMonthInput = date.month.toString().padStart(2, '0'),
                birthDayInput = date.day.toString().padStart(2, '0'),
                validationError = null
            )
        }
        calculateAge()
    }

    fun onTargetDateSelected(date: SimpleDate) {
        val system = _uiState.value.calendarSystem
        val today = SimpleDate.today(system)
        _uiState.update { state ->
            state.copy(
                targetDate = date,
                isCustomTargetDate = date != today,
                validationError = null
            )
        }
        val current = _uiState.value
        if (current.birthYearInput.isNotBlank() &&
            current.birthMonthInput.isNotBlank() &&
            current.birthDayInput.isNotBlank()
        ) {
            calculateAge()
        }
    }

    fun resetTargetDateToToday() {
        val system = _uiState.value.calendarSystem
        val today = SimpleDate.today(system)
        _uiState.update { state ->
            state.copy(
                targetDate = today,
                isCustomTargetDate = false,
                validationError = null
            )
        }
        val current = _uiState.value
        if (current.birthYearInput.isNotBlank() &&
            current.birthMonthInput.isNotBlank() &&
            current.birthDayInput.isNotBlank()
        ) {
            calculateAge()
        }
    }

    fun calculateAge() {
        val state = _uiState.value
        when (
            val outcome = AgeCalculator.validateAndCalculate(
                calendarSystem = state.calendarSystem,
                yearText = state.birthYearInput,
                monthText = state.birthMonthInput,
                dayText = state.birthDayInput,
                targetDate = state.targetDate
            )
        ) {
            is AgeCalculationOutcome.Success -> {
                _uiState.update {
                    it.copy(
                        calculationResult = outcome.result,
                        validationError = null
                    )
                }
            }
            is AgeCalculationOutcome.Error -> {
                _uiState.update {
                    it.copy(
                        validationError = outcome.error
                    )
                }
            }
        }
    }

    fun clearAll() {
        val system = _uiState.value.calendarSystem
        _uiState.value = AgeCalculatorUiState(
            calendarSystem = system,
            targetDate = SimpleDate.today(system)
        )
    }
}
