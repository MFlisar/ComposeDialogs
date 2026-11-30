package com.michaelflisar.composedialogs.dialogs.date

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import com.michaelflisar.composedialogs.dialogs.date.ui.internal.CalendarPageData
import com.michaelflisar.composedialogs.dialogs.date.ui.CalendarHeader
import com.michaelflisar.composedialogs.dialogs.date.ui.CalendarMonth
import com.michaelflisar.composedialogs.dialogs.date.ui.CalendarSelectListMonth
import com.michaelflisar.composedialogs.dialogs.date.ui.CalendarSelectListYear
import com.michaelflisar.composedialogs.dialogs.date.ui.internal.DatePickerViewState

/**
 * Renders only the date calendar using the caller-supplied [DateUIProvider].
 *
 * The caller creates a [DatePickerState] and independently places this calendar
 * and any controls that use that state. [config] controls formatting and behavior
 * as well as the supported year range.
 *
 * @param modifier modifier applied to the calendar content
 */
@Composable
fun DatePicker(
    uiProvider: DateUIProvider,
    state: DatePickerState,
    config: DatePickerConfig,
    modifier: Modifier = Modifier,
) {
    CalendarPickerContent(
        pagerState = state.pagerState,
        viewState = state.viewState,
        config = config,
        uiProvider = uiProvider,
        modifier = modifier
    ) { year, month ->
        CalendarMonth(state.date, config, year, month, uiProvider)
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
internal fun CalendarPickerContent(
    pagerState: PagerState,
    viewState: MutableState<DatePickerViewState>,
    config: DatePickerConfig,
    uiProvider: DateUIProvider,
    modifier: Modifier,
    calendarMonth: @Composable (year: Int, month: Int) -> Unit
) {
    val pageData = remember(pagerState.currentPage, config.years) {
        derivedStateOf {
            CalendarPageData(pagerState.currentPage, config.years)
        }
    }

    BackHandler(enabled = viewState.value != DatePickerViewState.Calendar) {
        viewState.value = DatePickerViewState.Calendar
    }

    val calendarItems: @Composable () -> Unit = {
        CalendarHeader(pagerState, config, pageData, viewState, uiProvider)
        when (viewState.value) {
            DatePickerViewState.Calendar -> {
                HorizontalPager(state = pagerState, verticalAlignment = Alignment.Top) {
                    val page = CalendarPageData(it, config.years)
                    calendarMonth(page.year, page.month)
                }
            }

            DatePickerViewState.SelectYear -> {
                CalendarSelectListYear(
                    pageData,
                    config,
                    pagerState,
                    viewState,
                    uiProvider
                )
            }

            DatePickerViewState.SelectMonth -> {
                CalendarSelectListMonth(pageData, config, pagerState, viewState, uiProvider)
            }
        }
    }
    Column(modifier = modifier.animateContentSize()) {
        calendarItems()
    }
}
