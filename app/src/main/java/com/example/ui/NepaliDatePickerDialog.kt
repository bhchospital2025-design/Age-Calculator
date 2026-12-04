package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.AgeCalculator
import com.example.domain.CalendarSystem
import com.example.domain.NepaliCalendarEngine
import com.example.domain.SimpleDate

private val WEEKDAY_HEADERS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun NepaliDatePickerDialog(
    initialDate: SimpleDate,
    onDateSelected: (SimpleDate) -> Unit,
    onDismiss: () -> Unit
) {
    val clampedInitialYear = initialDate.year.coerceIn(AgeCalculator.BS_MIN_YEAR, AgeCalculator.BS_MAX_YEAR)
    val clampedInitialMonth = initialDate.month.coerceIn(1, 12)
    val initialMaxDay = AgeCalculator.daysInBsMonth(clampedInitialYear, clampedInitialMonth)
    val clampedInitialDay = initialDate.day.coerceIn(1, initialMaxDay)

    var displayYear by remember { mutableIntStateOf(clampedInitialYear) }
    var displayMonth by remember { mutableIntStateOf(clampedInitialMonth) }
    var selectedDate by remember {
        mutableStateOf(SimpleDate(clampedInitialYear, clampedInitialMonth, clampedInitialDay))
    }

    var yearMenuExpanded by remember { mutableStateOf(false) }
    var monthMenuExpanded by remember { mutableStateOf(false) }

    val todayBs = remember { SimpleDate.todayBs() }
    val totalDaysInMonth = remember(displayYear, displayMonth) {
        NepaliCalendarEngine.daysInMonth(displayYear, displayMonth)
    }
    val leadingEmptyDays = remember(displayYear, displayMonth) {
        NepaliCalendarEngine.leadingEmptyDaysForMonth(displayYear, displayMonth)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nepali_date_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header with selected BS date & AD equivalent
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.nepali_picker_title),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = selectedDate.formatted(CalendarSystem.BS),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${AgeCalculator.bsMonthDevanagariName(selectedDate.month)} • ${SimpleDate.toAdFromBs(selectedDate).formatted(CalendarSystem.AD)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Month & Year Navigation Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            TextButton(
                                onClick = { monthMenuExpanded = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = AgeCalculator.bsMonthName(displayMonth),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Select month",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            DropdownMenu(
                                expanded = monthMenuExpanded,
                                onDismissRequest = { monthMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                (1..12).forEach { m ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${AgeCalculator.bsMonthName(m)} (${AgeCalculator.bsMonthDevanagariName(m)})")
                                        },
                                        onClick = {
                                            displayMonth = m
                                            monthMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            TextButton(
                                onClick = { yearMenuExpanded = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = displayYear.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Select year",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            DropdownMenu(
                                expanded = yearMenuExpanded,
                                onDismissRequest = { yearMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                (AgeCalculator.BS_MAX_YEAR downTo AgeCalculator.BS_MIN_YEAR).forEach { y ->
                                    DropdownMenuItem(
                                        text = { Text("$y BS") },
                                        onClick = {
                                            displayYear = y
                                            yearMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (displayMonth > 1) {
                                    displayMonth--
                                } else if (displayYear > AgeCalculator.BS_MIN_YEAR) {
                                    displayYear--
                                    displayMonth = 12
                                }
                            },
                            enabled = displayYear > AgeCalculator.BS_MIN_YEAR || displayMonth > 1
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous month"
                            )
                        }
                        IconButton(
                            onClick = {
                                if (displayMonth < 12) {
                                    displayMonth++
                                } else if (displayYear < AgeCalculator.BS_MAX_YEAR) {
                                    displayYear++
                                    displayMonth = 1
                                }
                            },
                            enabled = displayYear < AgeCalculator.BS_MAX_YEAR || displayMonth < 12
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next month"
                            )
                        }
                    }
                }

                // Weekday headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WEEKDAY_HEADERS.forEachIndexed { idx, dayName ->
                        Text(
                            text = dayName,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (idx == 6) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                // Calendar Grid (up to 6 rows of 7)
                val totalCells = leadingEmptyDays + totalDaysInMonth
                val rows = (totalCells + 6) / 7

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNumber = cellIndex - leadingEmptyDays + 1
                                if (dayNumber in 1..totalDaysInMonth) {
                                    val cellDate = SimpleDate(displayYear, displayMonth, dayNumber)
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == todayBs
                                    val isSaturday = col == 6

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .clickable { selectedDate = cellDate },
                                        shape = CircleShape,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> Color.Transparent
                                        },
                                        border = if (isToday && !isSelected) {
                                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            null
                                        }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = dayNumber.toString(),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    isSaturday -> MaterialTheme.colorScheme.secondary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Dialog Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            displayYear = todayBs.year
                            displayMonth = todayBs.month
                            selectedDate = todayBs
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(stringResource(R.string.action_jump_today))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("nepali_picker_cancel")
                        ) {
                            Text(stringResource(R.string.dialog_cancel))
                        }
                        TextButton(
                            onClick = { onDateSelected(selectedDate) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("nepali_picker_confirm")
                        ) {
                            Text(stringResource(R.string.dialog_confirm))
                        }
                    }
                }
            }
        }
    }
}
