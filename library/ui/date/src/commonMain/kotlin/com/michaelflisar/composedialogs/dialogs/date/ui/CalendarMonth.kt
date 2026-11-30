package com.michaelflisar.composedialogs.dialogs.date.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.michaelflisar.composedialogs.dialogs.date.DatePickerConfig
import com.michaelflisar.composedialogs.dialogs.date.DatePickerCellType
import com.michaelflisar.composedialogs.dialogs.date.DateRangePickerCellType
import com.michaelflisar.composedialogs.dialogs.date.DateRangePickerState
import com.michaelflisar.composedialogs.dialogs.date.utils.DateUtil
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import com.michaelflisar.composedialogs.dialogs.date.DateRangeUIProvider
import com.michaelflisar.composedialogs.dialogs.date.DateUIProvider

@Composable
internal fun CalendarMonth(
    state: MutableState<LocalDate>,
    config: DatePickerConfig,
    year: Int,
    month: Int,
    uiProvider: DateUIProvider
) {
    CalendarMonthContent(
        config = config,
        year = year,
        month = month,
        uiProvider = uiProvider,
        onDateClick = { state.value = it }
    ) { date, isCurrentMonth, today, modifier, onClick ->
        val selected = date == state.value
        val type = if (isCurrentMonth) {
            DatePickerCellType.CurrentMonth(selected = selected, today = today)
        } else {
            DatePickerCellType.OtherMonth(selected = selected)
        }
        uiProvider.CalendarCell(date, type, modifier, onClick)
    }
}

@Composable
internal fun CalendarRangeMonth(
    state: DateRangePickerState,
    config: DatePickerConfig,
    year: Int,
    month: Int,
    uiProvider: DateRangeUIProvider
) {
    CalendarMonthContent(
        config = config,
        year = year,
        month = month,
        uiProvider = uiProvider,
        onDateClick = state::onDateClick
    ) { date, isCurrentMonth, today, modifier, onClick ->
        val range = state.dateRange.value
        val selectedStart = date == range.start
        val selectedEnd = date == range.end
        val inRange = range.start != null &&
            range.end != null &&
            date >= range.start &&
            date <= range.end
        val enabled = isCurrentMonth && state.isDateSelectable(date)
        val type = if (isCurrentMonth) {
            DateRangePickerCellType.CurrentMonth(
                selectedStart = selectedStart,
                selectedEnd = selectedEnd,
                inRange = inRange,
                today = today,
                enabled = enabled
            )
        } else {
            DateRangePickerCellType.OtherMonth(
                selectedStart = selectedStart,
                selectedEnd = selectedEnd,
                inRange = inRange
            )
        }
        uiProvider.CalendarRangeCell(date, type, modifier) {
            if (enabled) {
                onClick()
            }
        }
    }
}

@Composable
private fun CalendarMonthContent(
    config: DatePickerConfig,
    year: Int,
    month: Int,
    uiProvider: DateUIProvider,
    onDateClick: (LocalDate) -> Unit,
    calendarCell: @Composable (
        date: LocalDate,
        isCurrentMonth: Boolean,
        today: Boolean,
        modifier: Modifier,
        onClick: () -> Unit
    ) -> Unit
) {
    val firstDayOfMonth = remember(year, month) {
        derivedStateOf {
            DateUtil.firstDateOfMonth(year, month)
        }
    }

    val lastDayOfMonth = remember(year, month) {
        derivedStateOf {
            DateUtil.lastDateOfMonth(year, month)
        }
    }

    val today = remember {
        derivedStateOf { DateUtil.today() }
    }

    val weekdays = DateUtil.getSortedWeekDays(config.firstDayOfWeek)

    val items = remember(year, month, config.firstDayOfWeek) {
        derivedStateOf {
            val colIndexOfFirstDay = weekdays.indexOf(firstDayOfMonth.value.dayOfWeek)
            val daysInGrid = colIndexOfFirstDay + lastDayOfMonth.value.day
            val cellCount = ((daysInGrid + 6) / 7) * 7
            List(cellCount) { index ->
                firstDayOfMonth.value.plus(index - colIndexOfFirstDay, DateTimeUnit.DAY)
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.wrapContentHeight().verticalScroll(rememberScrollState())
    ) {
        val modifierHeader = Modifier
            .weight(1f)
            .padding(4.dp)
        val modifierCell = Modifier
            .weight(1f)
            .height(config.dateCellHeight)

        val rows = items.value.size / 7
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(7) {
                CalendarCellHeader(uiProvider, config, weekdays[it], modifierHeader)
            }
        }
        repeat(rows) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(7) { col ->
                    val date = items.value[row * 7 + col]
                    val isCurrentMonth = date.year == year && date.month == firstDayOfMonth.value.month
                    calendarCell(
                        date,
                        isCurrentMonth,
                        date == today.value,
                        modifierCell
                    ) {
                        if (isCurrentMonth) {
                            onDateClick(date)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCellHeader(
    uiProvider: DateUIProvider,
    config: DatePickerConfig,
    dayOfWeek: DayOfWeek,
    modifier: Modifier
) {
    val text = config.formatterWeekDayLabel(dayOfWeek)
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        uiProvider.Text(
            text = text,
            modifier = Modifier,
            style = com.michaelflisar.composedialogs.dialogs.date.DateTextStyle.BodyMedium,
            color = null,
            textAlign = null,
            maxLines = 1
        )
    }
}
