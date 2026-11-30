package com.michaelflisar.composedialogs.dialogs.date

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.michaelflisar.composedialogs.dialogs.date.ui.CalendarRangeMonth

/**
 * Renders only the date-range calendar using the caller-supplied [DateRangeUIProvider].
 *
 * The caller creates a [DateRangePickerState] and independently places this calendar
 * and any controls that use that state.
 *
 * @param modifier modifier applied to the calendar
 */
@Composable
fun DateRangePicker(
    uiProvider: DateRangeUIProvider,
    state: DateRangePickerState,
    config: DatePickerConfig,
    modifier: Modifier = Modifier
) {
    val calendarState = state.calendarState
    CalendarPickerContent(
        pagerState = calendarState.pagerState,
        viewState = calendarState.viewState,
        config = config,
        uiProvider = uiProvider,
        modifier = modifier
    ) { year, month ->
        CalendarRangeMonth(state, config, year, month, uiProvider)
    }
}
