package com.example.ui

import com.example.domain.AgeCalculationResult
import com.example.domain.AgeValidationError
import com.example.domain.CalendarSystem
import com.example.domain.SimpleDate

data class AgeCalculatorUiState(
    val calendarSystem: CalendarSystem = CalendarSystem.BS,
    val birthYearInput: String = "",
    val birthMonthInput: String = "",
    val birthDayInput: String = "",
    val targetDate: SimpleDate = SimpleDate.today(CalendarSystem.BS),
    val isCustomTargetDate: Boolean = false,
    val calculationResult: AgeCalculationResult? = null,
    val validationError: AgeValidationError? = null
)
