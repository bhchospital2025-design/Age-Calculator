package com.example.domain

import java.util.Calendar
import kotlin.math.floor

enum class CalendarSystem {
    BS,
    AD
}

data class SimpleDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<SimpleDate> {

    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    /**
     * Converts this Gregorian (AD) date to days since 1970-01-01.
     */
    fun toEpochDay(): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = month.toLong()
        val doy = (153L * (m + if (m > 2) -3L else 9L) + 2L) / 5L + day.toLong() - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    fun prolepticMonth(): Long = year.toLong() * 12L + (month - 1).toLong()

    fun plusAdMonths(monthsToAdd: Long): SimpleDate {
        if (monthsToAdd == 0L) return this
        val newProleptic = prolepticMonth() + monthsToAdd
        val newYear = floor(newProleptic / 12.0).toInt()
        val newMonth = ((newProleptic % 12 + 12) % 12).toInt() + 1
        val maxDay = AgeCalculator.daysInAdMonth(newYear, newMonth)
        return SimpleDate(newYear, newMonth, day.coerceAtMost(maxDay))
    }

    fun plusBsMonths(monthsToAdd: Long): SimpleDate {
        if (monthsToAdd == 0L) return this
        val newProleptic = prolepticMonth() + monthsToAdd
        val newYear = floor(newProleptic / 12.0).toInt()
        val newMonth = ((newProleptic % 12 + 12) % 12).toInt() + 1
        val maxDay = AgeCalculator.daysInBsMonth(newYear, newMonth)
        return SimpleDate(newYear, newMonth, day.coerceAtMost(maxDay))
    }

    fun dayOfWeekName(calendarSystem: CalendarSystem): String {
        val adDate = when (calendarSystem) {
            CalendarSystem.AD -> this
            CalendarSystem.BS -> toAdFromBs(this)
        }
        val epochDay = adDate.toEpochDay()
        val dayIndex = (((epochDay + 4L) % 7L + 7L) % 7L).toInt()
        return DAY_NAMES[dayIndex]
    }

    fun formatted(calendarSystem: CalendarSystem): String {
        return when (calendarSystem) {
            CalendarSystem.AD -> "${AgeCalculator.adMonthShortName(month)} $day, $year AD"
            CalendarSystem.BS -> "${AgeCalculator.bsMonthName(month)} $day, $year BS"
        }
    }

    companion object {
        private val DAY_NAMES = listOf(
            "Sunday",
            "Monday",
            "Tuesday",
            "Wednesday",
            "Thursday",
            "Friday",
            "Saturday"
        )

        fun todayAd(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun todayBs(): SimpleDate {
            return toBsFromAd(todayAd()) ?: SimpleDate(2083, 8, 18)
        }

        fun today(calendarSystem: CalendarSystem): SimpleDate {
            return when (calendarSystem) {
                CalendarSystem.BS -> todayBs()
                CalendarSystem.AD -> todayAd()
            }
        }

        fun toAdFromBs(bsDate: SimpleDate): SimpleDate = NepaliCalendarEngine.toAd(bsDate)

        fun toBsFromAd(adDate: SimpleDate): SimpleDate? = NepaliCalendarEngine.toBs(adDate)

        fun fromUtcMillis(utcMillis: Long): SimpleDate {
            val epochDays = floor(utcMillis / 86_400_000.0).toLong()
            return fromEpochDay(epochDays)
        }

        fun toUtcMillis(date: SimpleDate): Long = date.toEpochDay() * 86_400_000L

        fun fromEpochDay(epochDay: Long): SimpleDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = z - era * 146097L
            val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
            val y = yoe + era * 400L
            val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
            val mp = (5L * doy + 2L) / 153L
            val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
            val m = (mp + if (mp < 10L) 3L else -9L).toInt()
            val finalYear = (y + if (m <= 2) 1L else 0L).toInt()
            return SimpleDate(finalYear, m, d)
        }
    }
}

sealed interface AgeValidationError {
    data object EmptyFields : AgeValidationError
    data class InvalidYear(val minYear: Int, val maxYear: Int, val system: CalendarSystem) : AgeValidationError
    data object InvalidMonth : AgeValidationError
    data class InvalidDay(val maxDays: Int, val monthName: String) : AgeValidationError
    data object BirthDateInFuture : AgeValidationError
}

data class AgeCalculationResult(
    val calendarSystem: CalendarSystem,
    val birthDate: SimpleDate,
    val targetDate: SimpleDate,
    val equivalentBirthDateText: String?,
    val equivalentTargetDateText: String?,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalMonthsRemainderDays: Int,
    val totalWeeks: Long,
    val totalWeeksRemainderDays: Int,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val bornDayOfWeek: String,
    val nextBirthdayMonths: Int,
    val nextBirthdayDays: Int,
    val nextBirthdayTotalDays: Long,
    val nextBirthdayDayOfWeek: String,
    val isBirthdayToday: Boolean
)

sealed interface AgeCalculationOutcome {
    data class Success(val result: AgeCalculationResult) : AgeCalculationOutcome
    data class Error(val error: AgeValidationError) : AgeCalculationOutcome
}

object AgeCalculator {

    const val AD_MIN_YEAR = 1850
    const val AD_MAX_YEAR = 2100

    const val BS_MIN_YEAR = NepaliCalendarEngine.MIN_BS_YEAR
    const val BS_MAX_YEAR = NepaliCalendarEngine.MAX_BS_YEAR

    private val AD_MONTH_SHORT_NAMES = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val AD_MONTH_FULL_NAMES = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val BS_MONTH_NAMES = listOf(
        "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )

    private val BS_MONTH_DEVANAGARI_NAMES = listOf(
        "बैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
        "कार्तिक", "मंसिर", "पुष", "माघ", "फागुन", "चैत"
    )

    fun minYear(system: CalendarSystem): Int =
        if (system == CalendarSystem.BS) BS_MIN_YEAR else AD_MIN_YEAR

    fun maxYear(system: CalendarSystem): Int =
        if (system == CalendarSystem.BS) BS_MAX_YEAR else AD_MAX_YEAR

    fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun daysInAdMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 0
        }
    }

    fun daysInBsMonth(year: Int, month: Int): Int =
        NepaliCalendarEngine.daysInMonth(year, month)

    fun daysInMonth(system: CalendarSystem, year: Int, month: Int): Int {
        return when (system) {
            CalendarSystem.BS -> daysInBsMonth(year, month)
            CalendarSystem.AD -> daysInAdMonth(year, month)
        }
    }

    fun isValidDate(system: CalendarSystem, year: Int, month: Int, day: Int): Boolean {
        if (year !in minYear(system)..maxYear(system)) return false
        if (month !in 1..12) return false
        val maxDays = daysInMonth(system, year, month)
        return day in 1..maxDays
    }

    fun adMonthShortName(month: Int): String =
        AD_MONTH_SHORT_NAMES.getOrElse(month - 1) { "" }

    fun adMonthFullName(month: Int): String =
        AD_MONTH_FULL_NAMES.getOrElse(month - 1) { "" }

    fun bsMonthName(month: Int): String =
        BS_MONTH_NAMES.getOrElse(month - 1) { "" }

    fun bsMonthDevanagariName(month: Int): String =
        BS_MONTH_DEVANAGARI_NAMES.getOrElse(month - 1) { "" }

    fun monthLabelForDropdown(system: CalendarSystem, month: Int): String {
        val padded = month.toString().padStart(2, '0')
        return when (system) {
            CalendarSystem.BS -> "$padded • ${bsMonthName(month)} (${bsMonthDevanagariName(month)})"
            CalendarSystem.AD -> "$padded • ${adMonthFullName(month)}"
        }
    }

    fun monthHelperText(system: CalendarSystem, month: Int): String {
        return when (system) {
            CalendarSystem.BS -> bsMonthName(month)
            CalendarSystem.AD -> adMonthShortName(month)
        }
    }

    fun validateAndCalculate(
        calendarSystem: CalendarSystem,
        yearText: String,
        monthText: String,
        dayText: String,
        targetDate: SimpleDate = SimpleDate.today(calendarSystem)
    ): AgeCalculationOutcome {
        val trimmedYear = yearText.trim()
        val trimmedMonth = monthText.trim()
        val trimmedDay = dayText.trim()

        if (trimmedYear.isEmpty() || trimmedMonth.isEmpty() || trimmedDay.isEmpty()) {
            return AgeCalculationOutcome.Error(AgeValidationError.EmptyFields)
        }

        val minY = minYear(calendarSystem)
        val maxY = maxYear(calendarSystem)
        val year = trimmedYear.toIntOrNull()
        if (year == null || year !in minY..maxY) {
            return AgeCalculationOutcome.Error(AgeValidationError.InvalidYear(minY, maxY, calendarSystem))
        }

        val month = trimmedMonth.toIntOrNull()
        if (month == null || month !in 1..12) {
            return AgeCalculationOutcome.Error(AgeValidationError.InvalidMonth)
        }

        val maxDays = daysInMonth(calendarSystem, year, month)
        val day = trimmedDay.toIntOrNull()
        if (day == null || day !in 1..maxDays) {
            val monthName = if (calendarSystem == CalendarSystem.BS) {
                "${bsMonthName(month)} $year"
            } else {
                adMonthFullName(month)
            }
            return AgeCalculationOutcome.Error(
                AgeValidationError.InvalidDay(
                    maxDays = maxDays,
                    monthName = monthName
                )
            )
        }

        val birthDate = SimpleDate(year, month, day)
        if (birthDate > targetDate) {
            return AgeCalculationOutcome.Error(AgeValidationError.BirthDateInFuture)
        }

        return AgeCalculationOutcome.Success(calculate(calendarSystem, birthDate, targetDate))
    }

    fun calculate(
        calendarSystem: CalendarSystem,
        birthDate: SimpleDate,
        targetDate: SimpleDate
    ): AgeCalculationResult {
        require(birthDate <= targetDate) { "Birth date must not be after target date" }

        val (years, months, days) = exactPeriod(calendarSystem, birthDate, targetDate)
        val totalMonths = years.toLong() * 12L + months.toLong()
        val totalDays = daysBetween(calendarSystem, birthDate, targetDate)
        val totalWeeks = totalDays / 7L
        val totalWeeksRemainderDays = (totalDays % 7L).toInt()
        val totalHours = totalDays * 24L
        val totalMinutes = totalHours * 60L

        val nextBirthday = computeNextBirthday(calendarSystem, birthDate, targetDate)
        val isBirthdayToday = nextBirthday == targetDate
        val (_, nextMonths, nextDays) = exactPeriod(calendarSystem, targetDate, nextBirthday)
        val nextBirthdayTotalDays = daysBetween(calendarSystem, targetDate, nextBirthday)

        val (eqBirthText, eqTargetText) = when (calendarSystem) {
            CalendarSystem.BS -> {
                val adBirth = SimpleDate.toAdFromBs(birthDate).formatted(CalendarSystem.AD)
                val adTarget = SimpleDate.toAdFromBs(targetDate).formatted(CalendarSystem.AD)
                adBirth to adTarget
            }
            CalendarSystem.AD -> {
                val bsBirth = SimpleDate.toBsFromAd(birthDate)?.formatted(CalendarSystem.BS)
                val bsTarget = SimpleDate.toBsFromAd(targetDate)?.formatted(CalendarSystem.BS)
                bsBirth to bsTarget
            }
        }

        return AgeCalculationResult(
            calendarSystem = calendarSystem,
            birthDate = birthDate,
            targetDate = targetDate,
            equivalentBirthDateText = eqBirthText,
            equivalentTargetDateText = eqTargetText,
            years = years,
            months = months,
            days = days,
            totalMonths = totalMonths,
            totalMonthsRemainderDays = days,
            totalWeeks = totalWeeks,
            totalWeeksRemainderDays = totalWeeksRemainderDays,
            totalDays = totalDays,
            totalHours = totalHours,
            totalMinutes = totalMinutes,
            bornDayOfWeek = birthDate.dayOfWeekName(calendarSystem),
            nextBirthdayMonths = nextMonths,
            nextBirthdayDays = nextDays,
            nextBirthdayTotalDays = nextBirthdayTotalDays,
            nextBirthdayDayOfWeek = nextBirthday.dayOfWeekName(calendarSystem),
            isBirthdayToday = isBirthdayToday
        )
    }

    private fun daysBetween(
        system: CalendarSystem,
        start: SimpleDate,
        end: SimpleDate
    ): Long {
        return when (system) {
            CalendarSystem.AD -> end.toEpochDay() - start.toEpochDay()
            CalendarSystem.BS -> NepaliCalendarEngine.daysBetween(start, end)
        }
    }

    private fun exactPeriod(
        system: CalendarSystem,
        start: SimpleDate,
        end: SimpleDate
    ): Triple<Int, Int, Int> {
        var totalMonths = end.prolepticMonth() - start.prolepticMonth()
        if (totalMonths > 0L && end.day < start.day) {
            totalMonths--
        }
        val intermediate = when (system) {
            CalendarSystem.AD -> start.plusAdMonths(totalMonths)
            CalendarSystem.BS -> start.plusBsMonths(totalMonths)
        }
        val days = daysBetween(system, intermediate, end).toInt()
        val years = (totalMonths / 12L).toInt()
        val months = (totalMonths % 12L).toInt()
        return Triple(years, months, days)
    }

    private fun computeNextBirthday(
        system: CalendarSystem,
        birthDate: SimpleDate,
        targetDate: SimpleDate
    ): SimpleDate {
        val thisYearMaxDay = daysInMonth(system, targetDate.year, birthDate.month)
        val candidateThisYear = SimpleDate(
            year = targetDate.year,
            month = birthDate.month,
            day = birthDate.day.coerceAtMost(thisYearMaxDay)
        )
        return if (candidateThisYear >= targetDate) {
            candidateThisYear
        } else {
            val nextYear = (targetDate.year + 1).coerceAtMost(maxYear(system))
            val nextYearMaxDay = daysInMonth(system, nextYear, birthDate.month)
            SimpleDate(
                year = nextYear,
                month = birthDate.month,
                day = birthDate.day.coerceAtMost(nextYearMaxDay)
            )
        }
    }
}
