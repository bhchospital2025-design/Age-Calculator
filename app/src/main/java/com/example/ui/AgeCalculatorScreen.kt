package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.domain.AgeCalculationResult
import com.example.domain.AgeCalculator
import com.example.domain.AgeValidationError
import com.example.domain.CalendarSystem
import com.example.domain.SimpleDate
import java.text.NumberFormat
import java.util.Locale

private enum class DatePickerTarget {
    BIRTH_DATE,
    TARGET_DATE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorScreen(
    viewModel: AgeCalculatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var activePicker by remember { mutableStateOf<DatePickerTarget?>(null) }

    val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val secondaryGlow = MaterialTheme.colorScheme.secondary.copy(alpha = 0.07f)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.75f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.85f),
                        radius = size.width * 0.65f
                    )
                )
            },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideLayout = maxWidth >= 760.dp

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EditorialHeader()
                        CalendarSystemToggle(
                            selectedSystem = uiState.calendarSystem,
                            onSelectSystem = viewModel::onCalendarSystemChanged
                        )
                        BirthDateInputCard(
                            uiState = uiState,
                            onYearChange = viewModel::onBirthYearChanged,
                            onMonthChange = viewModel::onBirthMonthChanged,
                            onMonthSelect = viewModel::onBirthMonthSelected,
                            onDayChange = viewModel::onBirthDayChanged,
                            onPickCalendar = { activePicker = DatePickerTarget.BIRTH_DATE },
                            onChangeTargetDate = { activePicker = DatePickerTarget.TARGET_DATE },
                            onResetToday = viewModel::resetTargetDateToToday,
                            onCalculate = viewModel::calculateAge,
                            onClear = viewModel::clearAll
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ResultSection(
                            calendarSystem = uiState.calendarSystem,
                            result = uiState.calculationResult
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        EditorialHeader()
                        CalendarSystemToggle(
                            selectedSystem = uiState.calendarSystem,
                            onSelectSystem = viewModel::onCalendarSystemChanged
                        )
                        BirthDateInputCard(
                            uiState = uiState,
                            onYearChange = viewModel::onBirthYearChanged,
                            onMonthChange = viewModel::onBirthMonthChanged,
                            onMonthSelect = viewModel::onBirthMonthSelected,
                            onDayChange = viewModel::onBirthDayChanged,
                            onPickCalendar = { activePicker = DatePickerTarget.BIRTH_DATE },
                            onChangeTargetDate = { activePicker = DatePickerTarget.TARGET_DATE },
                            onResetToday = viewModel::resetTargetDateToToday,
                            onCalculate = viewModel::calculateAge,
                            onClear = viewModel::clearAll
                        )
                        ResultSection(
                            calendarSystem = uiState.calendarSystem,
                            result = uiState.calculationResult
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    activePicker?.let { pickerTarget ->
        val system = uiState.calendarSystem
        val initialDate = when (pickerTarget) {
            DatePickerTarget.BIRTH_DATE -> {
                val y = uiState.birthYearInput.toIntOrNull()
                val m = uiState.birthMonthInput.toIntOrNull()
                val d = uiState.birthDayInput.toIntOrNull()
                if (y != null && m != null && d != null && AgeCalculator.isValidDate(system, y, m, d)) {
                    SimpleDate(y, m, d)
                } else {
                    if (system == CalendarSystem.BS) SimpleDate(2055, 1, 1) else SimpleDate(2000, 1, 1)
                }
            }
            DatePickerTarget.TARGET_DATE -> uiState.targetDate
        }

        if (system == CalendarSystem.BS) {
            NepaliDatePickerDialog(
                initialDate = initialDate,
                onDateSelected = { picked ->
                    when (pickerTarget) {
                        DatePickerTarget.BIRTH_DATE ->
                            viewModel.onBirthDatePickedFromCalendar(picked)
                        DatePickerTarget.TARGET_DATE ->
                            viewModel.onTargetDateSelected(picked)
                    }
                    activePicker = null
                },
                onDismiss = { activePicker = null }
            )
        } else {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = SimpleDate.toUtcMillis(initialDate)
            )

            DatePickerDialog(
                onDismissRequest = { activePicker = null },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val picked = SimpleDate.fromUtcMillis(millis)
                                when (pickerTarget) {
                                    DatePickerTarget.BIRTH_DATE ->
                                        viewModel.onBirthDatePickedFromCalendar(picked)
                                    DatePickerTarget.TARGET_DATE ->
                                        viewModel.onTargetDateSelected(picked)
                                }
                            }
                            activePicker = null
                        },
                        modifier = Modifier.testTag("date_picker_confirm")
                    ) {
                        Text(stringResource(R.string.dialog_confirm))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { activePicker = null },
                        modifier = Modifier.testTag("date_picker_cancel")
                    ) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Composable
private fun EditorialHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("header_kicker_badge")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.header_kicker),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text(
            text = stringResource(R.string.header_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = stringResource(R.string.header_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarSystemToggle(
    selectedSystem: CalendarSystem,
    onSelectSystem: (CalendarSystem) -> Unit
) {
    val options = listOf(
        CalendarSystem.BS to stringResource(R.string.calendar_system_bs),
        CalendarSystem.AD to stringResource(R.string.calendar_system_ad)
    )

    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calendar_system_toggle")
    ) {
        options.forEachIndexed { index, (system, label) ->
            SegmentedButton(
                selected = selectedSystem == system,
                onClick = { onSelectSystem(system) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag(
                    if (system == CalendarSystem.BS) "toggle_bs_button" else "toggle_ad_button"
                )
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun BirthDateInputCard(
    uiState: AgeCalculatorUiState,
    onYearChange: (String) -> Unit,
    onMonthChange: (String) -> Unit,
    onMonthSelect: (Int) -> Unit,
    onDayChange: (String) -> Unit,
    onPickCalendar: () -> Unit,
    onChangeTargetDate: () -> Unit,
    onResetToday: () -> Unit,
    onCalculate: () -> Unit,
    onClear: () -> Unit
) {
    val system = uiState.calendarSystem
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var monthDropdownExpanded by remember { mutableStateOf(false) }

    val parsedYear = uiState.birthYearInput.toIntOrNull()
    val yearHelper = when {
        system == CalendarSystem.BS -> {
            if (parsedYear != null && parsedYear in AgeCalculator.BS_MIN_YEAR..AgeCalculator.BS_MAX_YEAR) {
                "Bikram Sambat"
            } else {
                "${AgeCalculator.BS_MIN_YEAR}–${AgeCalculator.BS_MAX_YEAR}"
            }
        }
        parsedYear != null && parsedYear in AgeCalculator.AD_MIN_YEAR..AgeCalculator.AD_MAX_YEAR -> {
            if (AgeCalculator.isLeapYear(parsedYear)) "Leap year" else "AD year"
        }
        else -> stringResource(R.string.hint_birth_year)
    }

    val parsedMonth = uiState.birthMonthInput.toIntOrNull()
    val monthHelper = if (parsedMonth != null && parsedMonth in 1..12) {
        AgeCalculator.monthHelperText(system, parsedMonth)
    } else {
        "1–12"
    }

    val parsedDayMax = if (parsedYear != null && parsedMonth != null &&
        parsedYear in AgeCalculator.minYear(system)..AgeCalculator.maxYear(system) &&
        parsedMonth in 1..12
    ) {
        AgeCalculator.daysInMonth(system, parsedYear, parsedMonth)
    } else {
        null
    }
    val dayHelper = when {
        parsedDayMax != null -> "1–$parsedDayMax"
        system == CalendarSystem.BS -> "1–32"
        else -> stringResource(R.string.hint_birth_date)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (system == CalendarSystem.BS) {
                            stringResource(R.string.section_birth_date_bs)
                        } else {
                            stringResource(R.string.section_birth_date_ad)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = onPickCalendar,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pick_calendar_button"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = stringResource(R.string.action_pick_calendar),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Three explicit numeric inputs: Birth Year, Birth Month, Birth Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = uiState.birthYearInput,
                    onValueChange = { value ->
                        onYearChange(value)
                        if (value.filter { it.isDigit() }.length == 4) {
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("birth_year_input"),
                    label = {
                        Text(
                            text = stringResource(R.string.label_birth_year),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    placeholder = { Text(if (system == CalendarSystem.BS) "2055" else "1998") },
                    supportingText = { Text(yearHelper, maxLines = 1) },
                    singleLine = true,
                    isError = uiState.validationError is AgeValidationError.InvalidYear ||
                        (uiState.validationError is AgeValidationError.EmptyFields && uiState.birthYearInput.isBlank()),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Next) }
                    ),
                    shape = MaterialTheme.shapes.small,
                    colors = fieldColors
                )

                Box(modifier = Modifier.weight(1.15f)) {
                    OutlinedTextField(
                        value = uiState.birthMonthInput,
                        onValueChange = { value ->
                            onMonthChange(value)
                            val digits = value.filter { it.isDigit() }
                            if (digits.length == 2) {
                                focusManager.moveFocus(FocusDirection.Next)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("birth_month_input"),
                        label = {
                            Text(
                                text = stringResource(R.string.label_birth_month),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        placeholder = { Text(if (system == CalendarSystem.BS) "05" else "08") },
                        supportingText = { Text(monthHelper, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingIcon = {
                            IconButton(
                                onClick = { monthDropdownExpanded = true },
                                modifier = Modifier.testTag("month_dropdown_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Select birth month"
                                )
                            }
                        },
                        singleLine = true,
                        isError = uiState.validationError is AgeValidationError.InvalidMonth ||
                            (uiState.validationError is AgeValidationError.EmptyFields && uiState.birthMonthInput.isBlank()),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Next) }
                        ),
                        shape = MaterialTheme.shapes.small,
                        colors = fieldColors
                    )

                    DropdownMenu(
                        expanded = monthDropdownExpanded,
                        onDismissRequest = { monthDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        (1..12).forEach { monthNumber ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = AgeCalculator.monthLabelForDropdown(system, monthNumber),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                onClick = {
                                    onMonthSelect(monthNumber)
                                    monthDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.birthDayInput,
                    onValueChange = onDayChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("birth_date_input"),
                    label = {
                        Text(
                            text = stringResource(R.string.label_birth_date),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    placeholder = { Text(if (system == CalendarSystem.BS) "04" else "20") },
                    supportingText = { Text(dayHelper, maxLines = 1) },
                    singleLine = true,
                    isError = uiState.validationError is AgeValidationError.InvalidDay ||
                        (uiState.validationError is AgeValidationError.EmptyFields && uiState.birthDayInput.isBlank()),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            onCalculate()
                        }
                    ),
                    shape = MaterialTheme.shapes.small,
                    colors = fieldColors
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Target Date ("Calculate As Of") Row
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.section_target_date),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (uiState.isCustomTargetDate) {
                                    uiState.targetDate.formatted(system)
                                } else {
                                    "${stringResource(R.string.label_today)} (${uiState.targetDate.formatted(system)})"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.isCustomTargetDate) {
                            TextButton(
                                onClick = onResetToday,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reset_today_button"),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(stringResource(R.string.action_reset_today))
                            }
                        }
                        TextButton(
                            onClick = onChangeTargetDate,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("change_target_date_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(stringResource(R.string.action_change_target_date))
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.validationError != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                uiState.validationError?.let { error ->
                    val message = when (error) {
                        AgeValidationError.EmptyFields ->
                            stringResource(R.string.error_empty_fields)
                        is AgeValidationError.InvalidYear -> {
                            val label = if (error.system == CalendarSystem.BS) "BS" else "AD"
                            "Enter a valid $label year between ${error.minYear} and ${error.maxYear}."
                        }
                        AgeValidationError.InvalidMonth ->
                            stringResource(R.string.error_invalid_month)
                        is AgeValidationError.InvalidDay ->
                            "${error.monthName} has between 1 and ${error.maxDays} days."
                        AgeValidationError.BirthDateInFuture ->
                            stringResource(R.string.error_future_birth_date)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("validation_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        keyboardController?.hide()
                        onCalculate()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("calculate_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_calculate),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = {
                        keyboardController?.hide()
                        onClear()
                    },
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("clear_button"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.action_clear),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_clear),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultSection(
    calendarSystem: CalendarSystem,
    result: AgeCalculationResult?
) {
    AnimatedContent(
        targetState = result,
        transitionSpec = {
            (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                .togetherWith(fadeOut())
        },
        label = "age_result_transition"
    ) { currentResult ->
        if (currentResult == null) {
            EmptyStateCard(calendarSystem = calendarSystem)
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeroAgeCard(result = currentResult)
                NextBirthdayCard(result = currentResult)
                BreakdownGrid(result = currentResult)
            }
        }
    }
}

@Composable
private fun EmptyStateCard(calendarSystem: CalendarSystem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_state_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassEmpty,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = stringResource(R.string.empty_state_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (calendarSystem == CalendarSystem.BS) {
                    stringResource(R.string.empty_state_desc_bs)
                } else {
                    stringResource(R.string.empty_state_desc_ad)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeroAgeCard(result: AgeCalculationResult) {
    val highlightCircleColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.08f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_age_result_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        color = highlightCircleColor,
                        radius = size.width * 0.38f,
                        center = Offset(size.width * 0.92f, size.height * 0.15f)
                    )
                    drawCircle(
                        color = highlightCircleColor,
                        radius = size.width * 0.22f,
                        center = Offset(size.width * 0.08f, size.height * 0.92f)
                    )
                }
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.result_exact_age_title).uppercase(Locale.getDefault())} (${result.calendarSystem.name})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )

                    if (result.isBirthdayToday) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cake,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.badge_happy_birthday),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                // 3-Column Years / Months / Days Hero Display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroMetricColumn(
                        value = result.years.toString(),
                        label = if (result.years == 1) stringResource(R.string.unit_year) else stringResource(R.string.unit_years),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("result_years")
                    )

                    VerticalDivider(
                        modifier = Modifier.height(52.dp),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                    )

                    HeroMetricColumn(
                        value = result.months.toString(),
                        label = if (result.months == 1) stringResource(R.string.unit_month) else stringResource(R.string.unit_months),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("result_months")
                    )

                    VerticalDivider(
                        modifier = Modifier.height(52.dp),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                    )

                    HeroMetricColumn(
                        value = result.days.toString(),
                        label = if (result.days == 1) stringResource(R.string.unit_day) else stringResource(R.string.unit_days),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("result_days")
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Born on ${result.bornDayOfWeek}, ${result.birthDate.formatted(result.calendarSystem)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        result.equivalentBirthDateText?.let { eqBirth ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                    modifier = Modifier.size(15.dp)
                                )
                                val eqLabel = if (result.calendarSystem == CalendarSystem.BS) "AD Equivalent" else "BS Equivalent"
                                Text(
                                    text = "$eqLabel: $eqBirth",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun NextBirthdayCard(result: AgeCalculationResult) {
    val numberFormat = remember { NumberFormat.getIntegerInstance() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_birthday_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cake,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.section_next_birthday)} (${result.calendarSystem.name})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )

                if (result.isBirthdayToday) {
                    Text(
                        text = stringResource(R.string.next_birthday_today),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                } else {
                    val monthPart = if (result.nextBirthdayMonths == 1) "1 month" else "${result.nextBirthdayMonths} months"
                    val dayPart = if (result.nextBirthdayDays == 1) "1 day" else "${result.nextBirthdayDays} days"
                    Text(
                        text = "$monthPart, $dayPart left",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "${numberFormat.format(result.nextBirthdayTotalDays)} days away • Falls on ${result.nextBirthdayDayOfWeek}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakdownGrid(result: AgeCalculationResult) {
    val numberFormat = remember { NumberFormat.getIntegerInstance() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.section_life_breakdown),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BreakdownTile(
                icon = Icons.Rounded.DateRange,
                label = stringResource(R.string.stat_total_months),
                value = numberFormat.format(result.totalMonths),
                subtitle = "and ${result.totalMonthsRemainderDays} days",
                modifier = Modifier.weight(1f)
            )
            BreakdownTile(
                icon = Icons.Rounded.ViewWeek,
                label = stringResource(R.string.stat_total_weeks),
                value = numberFormat.format(result.totalWeeks),
                subtitle = "and ${result.totalWeeksRemainderDays} days",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BreakdownTile(
                icon = Icons.Rounded.CalendarToday,
                label = stringResource(R.string.stat_total_days),
                value = numberFormat.format(result.totalDays),
                subtitle = "total days lived",
                modifier = Modifier.weight(1f)
            )
            BreakdownTile(
                icon = Icons.Rounded.Schedule,
                label = stringResource(R.string.stat_total_hours),
                value = numberFormat.format(result.totalHours),
                subtitle = "${numberFormat.format(result.totalMinutes)} mins",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BreakdownTile(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
