package com.michaelflisar.composedialogs.dialogs.date

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import kotlinx.datetime.LocalDate
import com.michaelflisar.composedialogs.dialogs.date.utils.DateUtil

/**
 * A date range being selected by [DateRangePicker].
 *
 * A range may be empty or have only a start date while the user is choosing its end.
 * The first valid selection starts a range; selecting an earlier date starts it over.
 */
@Immutable
data class DateRange(
    val start: LocalDate? = null,
    val end: LocalDate? = null
) {
    init {
        require(start != null || end == null) { "A range cannot have an end date without a start date." }
        require(start == null || end == null || end >= start) {
            "The range end date must not be before its start date."
        }
    }

    internal fun select(date: LocalDate): DateRange {
        val currentStart = start
        return if (currentStart == null || end != null || date < currentStart) {
            DateRange(start = date)
        } else {
            DateRange(start = currentStart, end = date)
        }
    }
}

/**
 * Holds the selected range and calendar navigation state shared by [DateRangePicker] and caller controls.
 */
@Stable
class DateRangePickerState internal constructor(
    val dateRange: MutableState<DateRange>,
    internal val calendarState: DatePickerState,
    private val dateValidator: (LocalDate) -> Boolean
) {
    /** Whether the calendar is away from the month containing the selected range start. */
    val selectedDateEnabled: Boolean
        get() = calendarState.selectedDateEnabled

    /** Returns the calendar to the month containing the selected range start. */
    fun onSelectedDateClick() {
        calendarState.onSelectedDateClick()
    }

    internal fun isDateSelectable(date: LocalDate): Boolean = dateValidator(date)

    internal fun onDateClick(date: LocalDate) {
        if (dateValidator(date)) {
            dateRange.value = dateRange.value.select(date)
        }
    }
}

/**
 * Creates state to share between [DateRangePicker] and controls composed by the caller.
 *
 * [dateValidator] determines which dates can be selected as range endpoints.
 */
@Composable
fun rememberDateRangePickerState(
    dateRange: MutableState<DateRange>,
    config: DatePickerConfig,
    dateValidator: (LocalDate) -> Boolean = { true }
): DateRangePickerState {
    val calendarDate = remember(dateRange) { RangeAnchorState(dateRange) }
    val calendarState = rememberDatePickerState(calendarDate, config)

    return remember(dateRange, calendarState, dateValidator) {
        DateRangePickerState(dateRange, calendarState, dateValidator)
    }
}

private class RangeAnchorState(
    private val dateRange: MutableState<DateRange>
) : MutableState<LocalDate> {
    override operator fun component1(): LocalDate = value

    override operator fun component2(): (LocalDate) -> Unit = { value = it }

    override var value: LocalDate
        get() = dateRange.value.start ?: DateUtil.today()
        set(value) {
            dateRange.value = DateRange(start = value)
        }
}
