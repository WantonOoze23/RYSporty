package com.tyshko.rysporty.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.theme.ErrorRed
import com.tyshko.rysporty.ui.theme.Outline
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.util.formatDate
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Read-only field that opens a date picker on tap.
 * Dates after [maxDate] can't be selected; [initialDisplayed] is the month shown when nothing is picked yet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: Int? = null,
    maxDate: LocalDate = LocalDate.now(),
    initialDisplayed: LocalDate = maxDate,
    yearRange: IntRange = (maxDate.year - 120)..maxDate.year
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    // A disabled field doesn't consume clicks, so the Box above it receives them
    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value?.formatDate().orEmpty(),
            onValueChange = {},
            label = { Text(label) },
            enabled = false,
            singleLine = true,
            trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
            supportingText = error?.let { { Text(stringResource(it)) } },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = if (error != null) ErrorRed else Outline,
                disabledLabelColor = if (error != null) ErrorRed else TextSecondary,
                disabledTrailingIconColor = TextSecondary,
                disabledSupportingTextColor = ErrorRed
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { showPicker = true })
    }

    if (showPicker) {
        val maxMillis = maxDate.toUtcMillis()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = value?.toUtcMillis(),
            initialDisplayedMonthMillis = (value ?: initialDisplayed).toUtcMillis(),
            yearRange = yearRange,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= maxMillis
                override fun isSelectableYear(year: Int) = year <= maxDate.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        onValueChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showPicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
