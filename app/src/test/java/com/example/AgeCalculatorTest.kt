package com.example

import com.example.domain.AgeCalculationOutcome
import com.example.domain.AgeCalculator
import com.example.domain.AgeValidationError
import com.example.domain.CalendarSystem
import com.example.domain.SimpleDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeCalculatorTest {

    @Test
    fun exactAge_adStandardDateDifference() {
        val outcome = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.AD,
            yearText = "1998",
            monthText = "08",
            dayText = "15",
            targetDate = SimpleDate(2026, 12, 4)
        )
        assertTrue(outcome is AgeCalculationOutcome.Success)
        val result = (outcome as AgeCalculationOutcome.Success).result
        assertEquals(28, result.years)
        assertEquals(3, result.months)
        assertEquals(19, result.days)
        assertEquals("Saturday", result.bornDayOfWeek)
        assertFalse(result.isBirthdayToday)
        assertEquals(8, result.nextBirthdayMonths)
        assertEquals(11, result.nextBirthdayDays)
    }

    @Test
    fun exactAge_bsStandardDateAndAdEquivalence() {
        // 2055-05-04 BS = 1998-08-20 AD (Thursday)
        val outcome = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.BS,
            yearText = "2055",
            monthText = "05",
            dayText = "04",
            targetDate = SimpleDate(2083, 8, 19)
        )
        assertTrue(outcome is AgeCalculationOutcome.Success)
        val result = (outcome as AgeCalculationOutcome.Success).result
        assertEquals(CalendarSystem.BS, result.calendarSystem)
        assertEquals(28, result.years)
        assertEquals(3, result.months)
        assertEquals(15, result.days)
        assertEquals("Thursday", result.bornDayOfWeek)
        assertEquals("Aug 20, 1998 AD", result.equivalentBirthDateText)
        assertFalse(result.isBirthdayToday)
    }

    @Test
    fun bsConverter_anchorDateMatches2000Baisakh1() {
        val ad = SimpleDate.toAdFromBs(SimpleDate(2000, 1, 1))
        assertEquals(SimpleDate(1943, 4, 14), ad)

        val bs = SimpleDate.toBsFromAd(SimpleDate(1943, 4, 14))
        assertEquals(SimpleDate(2000, 1, 1), bs)
    }

    @Test
    fun exactAge_bsBirthdayToday() {
        val outcome = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.BS,
            yearText = "2057",
            monthText = "8",
            dayText = "19",
            targetDate = SimpleDate(2083, 8, 19)
        )
        assertTrue(outcome is AgeCalculationOutcome.Success)
        val result = (outcome as AgeCalculationOutcome.Success).result
        assertEquals(26, result.years)
        assertEquals(0, result.months)
        assertEquals(0, result.days)
        assertTrue(result.isBirthdayToday)
        assertEquals(0L, result.nextBirthdayTotalDays)
    }

    @Test
    fun exactAge_adLeapYearBirthDate() {
        val validLeap = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.AD,
            yearText = "2000",
            monthText = "2",
            dayText = "29",
            targetDate = SimpleDate(2026, 3, 1)
        )
        assertTrue(validLeap is AgeCalculationOutcome.Success)
        val result = (validLeap as AgeCalculationOutcome.Success).result
        assertEquals(26, result.years)
        assertEquals(0, result.months)
        assertEquals(1, result.days)

        val invalidNonLeap = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.AD,
            yearText = "2001",
            monthText = "2",
            dayText = "29",
            targetDate = SimpleDate(2026, 3, 1)
        )
        assertTrue(invalidNonLeap is AgeCalculationOutcome.Error)
        assertTrue((invalidNonLeap as AgeCalculationOutcome.Error).error is AgeValidationError.InvalidDay)
    }

    @Test
    fun validation_bsDayBoundsAndFutureDate() {
        val maxAshadh2055 = AgeCalculator.daysInBsMonth(2055, 3)
        assertTrue(maxAshadh2055 in 29..32)

        val overMaxDay = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.BS,
            yearText = "2055",
            monthText = "3",
            dayText = "33",
            targetDate = SimpleDate(2083, 8, 19)
        )
        assertTrue(overMaxDay is AgeCalculationOutcome.Error)
        assertTrue((overMaxDay as AgeCalculationOutcome.Error).error is AgeValidationError.InvalidDay)

        val futureBs = AgeCalculator.validateAndCalculate(
            calendarSystem = CalendarSystem.BS,
            yearText = "2085",
            monthText = "1",
            dayText = "1",
            targetDate = SimpleDate(2083, 8, 19)
        )
        assertEquals(AgeCalculationOutcome.Error(AgeValidationError.BirthDateInFuture), futureBs)
    }

    @Test
    fun validation_emptyAndOutOfRangeInputs() {
        val empty = AgeCalculator.validateAndCalculate(CalendarSystem.BS, "", "5", "10", SimpleDate(2083, 8, 19))
        assertEquals(AgeCalculationOutcome.Error(AgeValidationError.EmptyFields), empty)

        val badMonth = AgeCalculator.validateAndCalculate(CalendarSystem.BS, "2055", "13", "10", SimpleDate(2083, 8, 19))
        assertEquals(AgeCalculationOutcome.Error(AgeValidationError.InvalidMonth), badMonth)

        val badYear = AgeCalculator.validateAndCalculate(CalendarSystem.BS, "55", "5", "10", SimpleDate(2083, 8, 19))
        assertTrue(badYear is AgeCalculationOutcome.Error)
        assertTrue((badYear as AgeCalculationOutcome.Error).error is AgeValidationError.InvalidYear)
    }

    @Test
    fun epochDayAndCalendarConsistency() {
        val d1 = SimpleDate(2024, 1, 31)
        val d2 = SimpleDate(2024, 3, 30)
        val result = AgeCalculator.calculate(CalendarSystem.AD, d1, d2)
        assertEquals(0, result.years)
        assertEquals(1, result.months)
        assertEquals(30, result.days)
        assertEquals(59L, result.totalDays)
    }
}
