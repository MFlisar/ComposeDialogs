package com.michaelflisar.composedialogs.dialogs.date

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.datetime.LocalDate

private val DateRangeSaver = Saver<MutableState<DateRange>, List<Long>>(
    save = { state ->
        buildList {
            state.value.start?.let { add(it.toEpochDays()) }
            state.value.end?.let { add(it.toEpochDays()) }
        }
    },
    restore = { saved ->
        val range = when (saved.size) {
            0 -> DateRange()
            1 -> DateRange(start = LocalDate.fromEpochDays(saved[0]))
            2 -> DateRange(
                start = LocalDate.fromEpochDays(saved[0]),
                end = LocalDate.fromEpochDays(saved[1])
            )
            else -> error("Invalid saved date range.")
        }
        mutableStateOf(range)
    }
)

/** Remembers a saveable date range for a date-range picker. */
@Composable
fun rememberDateRangePickerDate(
    dateRange: DateRange = DateRange()
): MutableState<DateRange> = rememberSaveable(saver = DateRangeSaver) {
    mutableStateOf(dateRange)
}
